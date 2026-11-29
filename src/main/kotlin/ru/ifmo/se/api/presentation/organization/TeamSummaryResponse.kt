package ru.ifmo.se.api.presentation.organization

import java.util.UUID

data class TeamSummaryResponse(
    val id: UUID,
    val name: String,
)
