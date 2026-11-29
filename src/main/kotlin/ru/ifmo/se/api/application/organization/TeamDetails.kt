package ru.ifmo.se.api.application.organization

import ru.ifmo.se.api.domain.organization.Company
import ru.ifmo.se.api.domain.organization.Team
import ru.ifmo.se.api.domain.person.Person

data class TeamDetails(
    val team: Team,
    val company: Company,
    val teamlead: Person,
)
