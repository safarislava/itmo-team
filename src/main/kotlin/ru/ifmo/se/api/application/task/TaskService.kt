package ru.ifmo.se.api.application.task

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.common.map
import ru.ifmo.se.api.domain.contest.ContestRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.task.Task
import ru.ifmo.se.api.domain.task.TaskFilter
import ru.ifmo.se.api.domain.task.TaskId
import ru.ifmo.se.api.domain.task.TaskNotFoundException
import ru.ifmo.se.api.domain.task.TaskRepository
import ru.ifmo.se.api.domain.task.TestRepository
import java.time.Instant

@Service
class TaskService(
    private val taskRepository: TaskRepository,
    private val testRepository: TestRepository,
    private val contestRepository: ContestRepository,
    private val personRepository: PersonRepository,
    private val taskPolicy: TaskPolicy,
    private val testStorage: TestStorage,
) {
    @ReadOnlyDataAccess
    fun getTasks(
        caller: Person,
        pageQuery: PageQuery,
        filter: TaskFilter,
    ): PageResult<TaskDetails> {
        val paged = taskRepository.findAll(filter, pageQuery)
        val authorsById = personRepository.findAllById(paged.items.map { it.authorId }).associateBy { it.id }
        return paged.map { task ->
            val author = authorsById[task.authorId] ?: caller
            TaskDetails(task = task, author = author)
        }
    }

    @ReadOnlyDataAccess
    fun getTask(
        caller: Person,
        taskId: TaskId,
    ): TaskDetails {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        val isParticipant =
            contestRepository.isCandidateParticipantOfRunningContestWithTask(
                candidateId = caller.id,
                taskId = taskId,
                now = Instant.now(),
            )
        taskPolicy.checkCanView(caller, isParticipant)

        val author = personRepository.findById(task.authorId) ?: caller
        return TaskDetails(task = task, author = author)
    }

    @WriteDataAccess
    @Transactional
    fun createTask(
        caller: Person,
        command: CreateTaskCommand,
    ): TaskDetails {
        val task =
            Task(
                id = TaskId.generate(),
                authorId = caller.id,
                name = command.name,
                description = command.description,
                timeLimit = command.timeLimit,
                memoryLimit = command.memoryLimit,
            )
        val saved = taskRepository.save(task)
        return TaskDetails(task = saved, author = caller)
    }

    @WriteDataAccess
    @Transactional
    fun updateTask(
        caller: Person,
        taskId: TaskId,
        command: UpdateTaskCommand,
    ): TaskDetails {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        taskPolicy.checkCanModify(caller, task)

        val updated =
            task.copy(
                name = command.name,
                description = command.description,
                timeLimit = command.timeLimit,
                memoryLimit = command.memoryLimit,
            )
        val saved = taskRepository.save(updated)
        val author = personRepository.findById(saved.authorId) ?: caller
        return TaskDetails(task = saved, author = author)
    }

    @WriteDataAccess
    @Transactional
    fun deleteTask(
        caller: Person,
        taskId: TaskId,
    ) {
        val task = taskRepository.findById(taskId) ?: throw TaskNotFoundException()
        taskPolicy.checkCanDelete(caller, task)

        val tests = testRepository.findByTaskId(taskId)
        tests.forEach { test ->
            testStorage.delete(test.inputS3key, test.outputS3key)
        }

        taskRepository.delete(taskId)
    }
}
