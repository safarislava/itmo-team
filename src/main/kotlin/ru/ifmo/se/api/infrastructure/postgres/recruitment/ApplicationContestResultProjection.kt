package ru.ifmo.se.api.infrastructure.postgres.recruitment

import java.util.UUID

data class ApplicationContestResultProjection(
    val contestId: UUID,
    val contestName: String,
    val totalTasks: Int,
    val tasksSolved: Int,
    val submissionsCount: Int,
    val aiScoreAverage: Double?,
    val score: Double,
)
