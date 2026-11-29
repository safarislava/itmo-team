package ru.ifmo.se.api.domain.person

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId

data class PersonFilter(
    val search: String? = null,
    val role: PersonRole? = null,
    val companyId: CompanyId? = null,
    val teamId: TeamId? = null,
)
