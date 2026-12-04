package ru.ifmo.se.api.application.submission

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.application.common.inTransaction
import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.common.map
import ru.ifmo.se.api.domain.contest.CandidateNotParticipantException
import ru.ifmo.se.api.domain.contest.Contest
import ru.ifmo.se.api.domain.contest.ContestNotFoundException
import ru.ifmo.se.api.domain.contest.ContestNotRunningException
import ru.ifmo.se.api.domain.contest.ContestRepository
import ru.ifmo.se.api.domain.contest.ContestTask
import ru.ifmo.se.api.domain.contest.ContestTaskRepository
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.submission.LanguageNotFoundException
import ru.ifmo.se.api.domain.submission.LanguageRepository
import ru.ifmo.se.api.domain.submission.Submission
import ru.ifmo.se.api.domain.submission.SubmissionAttemptsExhaustedException
import ru.ifmo.se.api.domain.submission.SubmissionCreatedEvent
import ru.ifmo.se.api.domain.submission.SubmissionFilter
import ru.ifmo.se.api.domain.submission.SubmissionId
import ru.ifmo.se.api.domain.submission.SubmissionNotFoundException
import ru.ifmo.se.api.domain.submission.SubmissionPayloadTooLargeException
import ru.ifmo.se.api.domain.submission.SubmissionRepository
import ru.ifmo.se.api.domain.submission.SubmissionStatus
import ru.ifmo.se.api.domain.task.TaskNotFoundException
import ru.ifmo.se.api.domain.task.TaskNotPartOfContestException
import ru.ifmo.se.api.domain.task.TaskRepository
import java.time.Instant

@Service
class SubmissionService(
    private val submissionRepository: SubmissionRepository,
    private val contestRepository: ContestRepository,
    private val contestTaskRepository: ContestTaskRepository,
    private val taskRepository: TaskRepository,
    private val languageRepository: LanguageRepository,
    private val personRepository: PersonRepository,
    private val submissionPolicy: SubmissionPolicy,
    private val submissionStorage: SubmissionStorage,
    private val eventPublisher: ApplicationEventPublisher,
    private val transactionTemplate: TransactionTemplate,
) {
    @ReadOnlyDataAccess
    fun listSubmissions(
        caller: Person,
        pageQuery: PageQuery,
        filter: SubmissionFilter,
    ): PageResult<SubmissionDetails> {
        val scopedFilter =
            submissionPolicy.applyFilterScope(caller, filter)
                ?: return PageResult.empty(pageQuery.pageNumber)

        val page = submissionRepository.findAll(scopedFilter, pageQuery)
        val sendersById = personRepository.findAllById(page.items.map { it.senderId }).associateBy { it.id }
        val languagesById = languageRepository.findAllById(page.items.map { it.languageId }).associateBy { it.id }

        return page.map { submission ->
            val sender = sendersById[submission.senderId] ?: caller
            val language =
                languagesById[submission.languageId]
                    ?: throw LanguageNotFoundException()
            SubmissionDetails(
                submission = submission,
                sender = sender,
                language = language,
            )
        }
    }

    @ReadOnlyDataAccess
    fun getSubmission(
        caller: Person,
        id: SubmissionId,
    ): SubmissionDetails {
        val submission = submissionRepository.findById(id) ?: throw SubmissionNotFoundException()
        val contestCompanyIds = contestRepository.findCompanyIdsByContestId(submission.contestId)
        submissionPolicy.checkCanView(caller, submission, contestCompanyIds)

        val sender =
            personRepository.findById(submission.senderId)
                ?: throw SubmissionNotFoundException()
        val language =
            languageRepository.findById(submission.languageId)
                ?: throw LanguageNotFoundException()

        return SubmissionDetails(
            submission = submission,
            sender = sender,
            language = language,
        )
    }

    @ReadOnlyDataAccess
    fun getSubmissionSource(
        caller: Person,
        id: SubmissionId,
    ): String {
        val submission = submissionRepository.findById(id) ?: throw SubmissionNotFoundException()
        val contestCompanyIds = contestRepository.findCompanyIdsByContestId(submission.contestId)
        submissionPolicy.checkCanView(caller, submission, contestCompanyIds)

        val bytes = submissionStorage.loadSnapshot(submission.snapshotS3key)
        return bytes.toString(Charsets.UTF_8)
    }

    @WriteDataAccess
    fun createSubmission(
        caller: Person,
        command: CreateSubmissionCommand,
    ): SubmissionDetails {
        submissionPolicy.checkCanCreate(caller)

        val sourceBytes = command.sourceCode.toByteArray(Charsets.UTF_8)
        if (sourceBytes.size > MAX_SOURCE_CODE_SIZE) {
            throw SubmissionPayloadTooLargeException()
        }

        val contest = contestRepository.findById(command.contestId) ?: throw ContestNotFoundException()
        if (!contestRepository.isParticipant(command.contestId, caller.id)) {
            throw CandidateNotParticipantException()
        }

        taskRepository.findById(command.taskId) ?: throw TaskNotFoundException()
        val contestTask =
            contestTaskRepository.findById(command.contestId, command.taskId)
                ?: throw TaskNotPartOfContestException()
        val language = languageRepository.findById(command.languageId) ?: throw LanguageNotFoundException()

        resolveAttempt(caller, contest, contestTask)

        val snapshotKey = submissionStorage.storeSnapshot(sourceBytes)

        val saved =
            transactionTemplate.inTransaction {
                val (now, attempt) = resolveAttempt(caller, contest, contestTask)
                val persisted =
                    submissionRepository.save(
                        Submission(
                            id = SubmissionId.generate(),
                            senderId = caller.id,
                            contestId = command.contestId,
                            taskId = command.taskId,
                            languageId = command.languageId,
                            snapshotS3key = snapshotKey,
                            status = SubmissionStatus.QUEUED,
                            attempt = attempt,
                            aiScore = null,
                            submittedAt = now,
                            leaseToken = null,
                            leaseUntil = null,
                            retryCount = 0,
                            response = null,
                        ),
                    )
                eventPublisher.publishEvent(
                    SubmissionCreatedEvent(
                        submissionId = persisted.id,
                        sourceCode = command.sourceCode,
                        languageName = language.name,
                    ),
                )
                persisted
            }

        return SubmissionDetails(
            submission = saved,
            sender = caller,
            language = language,
        )
    }

    private fun resolveAttempt(
        caller: Person,
        contest: Contest,
        contestTask: ContestTask,
    ): Pair<Instant, Int> {
        val now = Instant.now()
        if (now.isBefore(contest.scheduledTime) || now.isAfter(contest.endTime)) {
            throw ContestNotRunningException()
        }

        val attemptsCount = submissionRepository.countAttempts(caller.id, contest.id, contestTask.taskId)
        if (attemptsCount >= contestTask.maxAttempts) {
            throw SubmissionAttemptsExhaustedException()
        }
        return now to attemptsCount + 1
    }

    private companion object {
        private const val MAX_SOURCE_CODE_SIZE = 2 * 1024 * 1024 // 2 MB
    }
}
