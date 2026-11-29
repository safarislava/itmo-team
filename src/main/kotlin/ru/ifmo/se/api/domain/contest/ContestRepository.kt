package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.task.TaskId
import ru.ifmo.se.api.domain.vacancy.VacancyId
import java.time.Instant

interface ContestRepository {
    fun findById(id: ContestId): Contest?

    fun findAll(
        filter: ContestFilter,
        pageQuery: PageQuery,
    ): PageResult<Contest>

    fun save(contest: Contest): Contest

    fun delete(id: ContestId)

    fun isCandidateParticipantOfRunningContestWithTask(
        candidateId: PersonId,
        taskId: TaskId,
        now: Instant,
    ): Boolean

    fun isParticipant(
        contestId: ContestId,
        candidateId: PersonId,
    ): Boolean

    fun findCompanyIdsByContestId(contestId: ContestId): Set<CompanyId>

    fun findByVacancyId(vacancyId: VacancyId): List<Contest>

    fun addParticipant(
        contestId: ContestId,
        personId: PersonId,
    )
}
