package ru.ifmo.se.api.domain.interview

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.vacancy.VacancyId
import java.time.Instant

interface InterviewRepository {
    fun findById(id: InterviewId): Interview?

    fun findAll(
        filter: InterviewFilter,
        pageQuery: PageQuery,
    ): PageResult<Interview>

    fun save(interview: Interview): Interview

    fun scheduleInterview(
        applicationId: ApplicationId,
        scheduledStart: Instant,
        scheduledEnd: Instant,
    )

    fun findLatestScheduled(
        candidateId: PersonId,
        vacancyId: VacancyId,
        scheduledStart: Instant,
    ): Interview?
}
