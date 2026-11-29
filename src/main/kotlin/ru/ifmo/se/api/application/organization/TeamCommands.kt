package ru.ifmo.se.api.application.organization

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.person.PersonId

data class CreateTeamCommand(
    val name: String,
    val teamleadId: PersonId,
    val companyId: CompanyId? = null,
)

data class UpdateTeamCommand(
    val name: String,
    val teamleadId: PersonId? = null,
)
