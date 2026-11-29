package ru.ifmo.se.api.presentation.analytics

import ru.ifmo.se.api.presentation.recruitment.HiringApplicationsResponse
import java.time.LocalDate

data class HiringStatisticsResponse(
    val from: LocalDate,
    val to: LocalDate,
    val openVacancies: Int,
    val closedVacancies: Int,
    val applications: HiringApplicationsResponse,
)
