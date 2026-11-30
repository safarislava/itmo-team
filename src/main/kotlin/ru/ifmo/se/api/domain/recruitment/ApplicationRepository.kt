package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult
import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.vacancy.VacancyId

interface ApplicationRepository {
    fun findById(id: ApplicationId): Application?

    fun findByCandidateIdAndVacancyId(
        candidateId: PersonId,
        vacancyId: VacancyId,
    ): Application?

    fun findAllByVacancyId(vacancyId: VacancyId): List<Application>

    fun findAllByResumeId(resumeId: ResumeId): List<Application>

    fun findAllByFormId(formId: FormId): List<Application>

    fun findAll(
        filter: ApplicationFilter,
        pageQuery: PageQuery,
    ): PageResult<Application>

    fun save(application: Application): Application

    fun delete(application: Application)

    fun findContestResults(
        vacancyId: VacancyId,
        candidateId: PersonId,
    ): List<ApplicationContestResult>
}
