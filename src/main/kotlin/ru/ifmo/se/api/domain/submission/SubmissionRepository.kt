package ru.ifmo.se.api.domain.submission

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.task.TaskId

interface SubmissionRepository {
    fun findById(id: SubmissionId): Submission?

    fun findAll(
        filter: SubmissionFilter,
        pageQuery: PageQuery,
    ): PageResult<Submission>

    fun save(submission: Submission): Submission

    fun updateAiScore(
        id: SubmissionId,
        aiScore: Short,
    )

    fun countAttempts(
        senderId: PersonId,
        contestId: ContestId,
        taskId: TaskId,
    ): Int

    fun findQueued(limit: Int): List<SubmissionId>

    fun findExistingS3Keys(keys: Collection<String>): Set<String>
}
