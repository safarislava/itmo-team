package ru.ifmo.se.api.presentation.analytics

import ru.ifmo.se.api.domain.analytics.Granularity
import ru.ifmo.se.api.presentation.person.PersonSummaryResponse

data class PersonStatisticsResponse(
    val person: PersonSummaryResponse,
    val totals: ActivityMetricsResponse,
    val points: List<ProductivityPointResponse>,
    val granularity: Granularity,
)
