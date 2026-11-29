package ru.ifmo.se.api.domain.submission

import ru.ifmo.se.api.domain.contest.ContestId
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.task.TaskId

data class SubmissionFilter(
    val contestId: ContestId? = null,
    val taskId: TaskId? = null,
    val senderId: PersonId? = null,
    val status: SubmissionStatus? = null,
    val companyId: CompanyId? = null,
)
