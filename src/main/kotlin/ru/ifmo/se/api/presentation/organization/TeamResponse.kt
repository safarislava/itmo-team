package ru.ifmo.se.api.presentation.organization

import ru.ifmo.se.api.presentation.person.PersonSummaryResponse
import java.util.UUID

data class TeamResponse(
    val id: UUID,
    val name: String,
    val company: CompanyResponse,
    val teamlead: PersonSummaryResponse,
)
