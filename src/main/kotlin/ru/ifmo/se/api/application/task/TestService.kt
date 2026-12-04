package ru.ifmo.se.api.application.task

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.application.common.inTransaction
import ru.ifmo.se.api.domain.contest.ContestRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.domain.task.TaskId
import ru.ifmo.se.api.domain.task.TaskNotFoundException
import ru.ifmo.se.api.domain.task.TaskRepository
import ru.ifmo.se.api.domain.task.Test
import ru.ifmo.se.api.domain.task.TestId
import ru.ifmo.se.api.domain.task.TestNotFoundException
import ru.ifmo.se.api.domain.task.TestRepository
import java.time.Instant

@Service
class TestService(
    private val testRepository: TestRepository,
    private val taskRepository: TaskRepository,
    private val contestRepository: ContestRepository,
    private val testPolicy: TestPolicy,
    private val testStorage: TestStorage,
    private val testArchiveExtractor: TestArchiveExtractor,
    private val transactionTemplate: TransactionTemplate,
) {
    @ReadOnlyDataAccess
    fun listTests(
        caller: Person,
        taskId: TaskId,
    ): List<TestDetails> {
        taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        val isParticipant =
            contestRepository.isCandidateParticipantOfRunningContestWithTask(
                candidateId = caller.id,
                taskId = taskId,
                now = Instant.now(),
            )
        testPolicy.checkCanView(caller, isParticipant)

        val tests =
            if (caller.role == PersonRole.CANDIDATE) {
                testRepository.findVisibleByTaskId(taskId)
            } else {
                testRepository.findByTaskId(taskId)
            }

        return tests.map { test ->
            TestDetails(
                id = test.id,
                taskId = test.taskId,
                input = testStorage.loadInput(test.inputS3key),
                output = testStorage.loadOutput(test.outputS3key),
                hidden = test.isHidden,
            )
        }
    }

    @WriteDataAccess
    fun createTest(
        caller: Person,
        taskId: TaskId,
        command: CreateTestCommand,
    ): TestDetails {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        testPolicy.checkCanManage(caller, task)

        val testId = TestId.generate()
        val keys = testStorage.save(testId, command.input, command.output)
        val test =
            Test(
                id = testId,
                taskId = taskId,
                inputS3key = keys.inputKey,
                outputS3key = keys.outputKey,
                isHidden = command.hidden,
            )

        transactionTemplate.inTransaction {
            taskRepository.findById(taskId) ?: throw TaskNotFoundException()
            testRepository.save(test)
        }

        return TestDetails(
            id = testId,
            taskId = taskId,
            input = command.input,
            output = command.output,
            hidden = command.hidden,
        )
    }

    @WriteDataAccess
    fun updateTest(
        caller: Person,
        taskId: TaskId,
        testId: TestId,
        command: UpdateTestCommand,
    ): TestDetails {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        testPolicy.checkCanManage(caller, task)
        findTaskTestOrThrow(taskId, testId)

        val keys = testStorage.save(testId, command.input, command.output)

        transactionTemplate.inTransaction {
            val test = findTaskTestOrThrow(taskId, testId)
            testRepository.save(
                test.copy(
                    inputS3key = keys.inputKey,
                    outputS3key = keys.outputKey,
                    isHidden = command.hidden,
                ),
            )
        }

        return TestDetails(
            id = testId,
            taskId = taskId,
            input = command.input,
            output = command.output,
            hidden = command.hidden,
        )
    }

    @WriteDataAccess
    @Transactional
    fun deleteTest(
        caller: Person,
        taskId: TaskId,
        testId: TestId,
    ) {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        testPolicy.checkCanManage(caller, task)
        findTaskTestOrThrow(taskId, testId)

        testRepository.delete(testId)
    }

    @WriteDataAccess
    fun replaceTests(
        caller: Person,
        taskId: TaskId,
        command: ReplaceTestsCommand,
    ): List<TestDetails> {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        testPolicy.checkCanManage(caller, task)

        val archiveTests = testArchiveExtractor.extract(command.bytes)
        val savedTests =
            archiveTests.map { (input, output) ->
                val testId = TestId.generate()
                val keys = testStorage.save(testId, input, output)
                val domainTest =
                    Test(
                        id = testId,
                        taskId = taskId,
                        inputS3key = keys.inputKey,
                        outputS3key = keys.outputKey,
                        isHidden = true,
                    )
                val details =
                    TestDetails(
                        id = testId,
                        taskId = taskId,
                        input = input,
                        output = output,
                        hidden = true,
                    )
                domainTest to details
            }

        transactionTemplate.inTransaction {
            taskRepository.findById(taskId) ?: throw TaskNotFoundException()
            testRepository.deleteAllByTaskId(taskId)
            testRepository.saveAll(savedTests.map { it.first })
        }
        return savedTests.map { it.second }
    }

    private fun findTaskTestOrThrow(
        taskId: TaskId,
        testId: TestId,
    ): Test {
        val test = testRepository.findById(testId) ?: throw TestNotFoundException()
        if (test.taskId != taskId) {
            throw TestNotFoundException()
        }
        return test
    }
}
