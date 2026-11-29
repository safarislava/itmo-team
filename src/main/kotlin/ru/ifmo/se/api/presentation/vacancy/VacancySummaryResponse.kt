package ru.ifmo.se.api.presentation.vacancy

import ru.ifmo.se.api.domain.vacancy.VacancyStatus
import java.util.UUID

data class VacancySummaryResponse(
    val id: UUID,
    val title: String,
    val status: VacancyStatus,
)
