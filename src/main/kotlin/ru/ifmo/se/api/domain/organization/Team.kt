package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.person.PersonId

data class Team(
    val id: TeamId,
    val name: String,
    val companyId: CompanyId,
    val teamleadId: PersonId,
)
