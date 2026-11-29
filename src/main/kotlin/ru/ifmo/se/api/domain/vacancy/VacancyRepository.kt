package ru.ifmo.se.api.domain.vacancy

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.contest.ContestId

interface VacancyRepository {
    fun findById(id: VacancyId): Vacancy?

    fun findAllById(ids: Iterable<VacancyId>): List<Vacancy>

    fun findAllSummaries(
        filter: VacancyFilter,
        pageQuery: PageQuery,
    ): PageResult<VacancySummary>

    fun save(vacancy: Vacancy): Vacancy

    fun delete(id: VacancyId)

    fun attachContest(
        vacancyId: VacancyId,
        contestId: ContestId,
    )

    fun detachContest(
        vacancyId: VacancyId,
        contestId: ContestId,
    )

    fun isContestAttached(
        vacancyId: VacancyId,
        contestId: ContestId,
    ): Boolean

    fun countContests(vacancyId: VacancyId): Long
}
