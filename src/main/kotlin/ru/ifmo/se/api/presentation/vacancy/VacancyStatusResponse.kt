package ru.ifmo.se.api.presentation.vacancy

import java.util.UUID

data class VacancyStatusResponse(
    val vacancy: VacancyResponse,
    val rejectedApplicationIds: List<UUID>,
)
