package ru.ifmo.se.api.presentation.contest

import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.presentation.person.PersonSummaryResponse
import ru.ifmo.se.api.presentation.recruitment.ScoreMetricsResponse
import java.util.UUID

data class LeaderboardEntryResponse(
    val applicationId: UUID,
    val candidate: PersonSummaryResponse,
    val resumeId: UUID,
    val formId: UUID,
    val status: ApplicationStatus,
    val score: Double,
    val scoreMetrics: ScoreMetricsResponse? = null,
)
