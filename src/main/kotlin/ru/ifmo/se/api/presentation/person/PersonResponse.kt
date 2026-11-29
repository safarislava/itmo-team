package ru.ifmo.se.api.presentation.person

import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.presentation.organization.CompanySummaryResponse
import ru.ifmo.se.api.presentation.organization.TeamSummaryResponse
import java.util.UUID

data class PersonResponse(
    val id: UUID,
    val name: String,
    val email: String,
    val role: PersonRole,
    val company: CompanySummaryResponse? = null,
    val team: TeamSummaryResponse? = null,
    val githubUsername: String? = null,
)
