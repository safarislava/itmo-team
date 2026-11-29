package ru.ifmo.se.api.domain.interview

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.vacancy.VacancyId
import java.time.Instant

data class InterviewFilter(
    val candidateId: PersonId? = null,
    val teamleadId: PersonId? = null,
    val vacancyId: VacancyId? = null,
    val companyId: CompanyId? = null,
    val applicationId: ApplicationId? = null,
    val status: InterviewStatus? = null,
    val dateFrom: Instant? = null,
    val dateTo: Instant? = null,
)
