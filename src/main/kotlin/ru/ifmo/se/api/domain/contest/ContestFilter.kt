package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.vacancy.VacancyId
import java.time.Instant

data class ContestFilter(
    val dateFrom: Instant? = null,
    val dateTo: Instant? = null,
    val vacancyId: VacancyId? = null,
    val participantId: PersonId? = null,
    val companyId: CompanyId? = null,
)
