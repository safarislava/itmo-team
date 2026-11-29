package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.vacancy.VacancyId

data class ApplicationFilter(
    val vacancyId: VacancyId? = null,
    val teamId: TeamId? = null,
    val candidateId: PersonId? = null,
    val companyId: CompanyId? = null,
    val status: ApplicationStatus? = null,
)
