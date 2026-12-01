package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.contest.ContestId

data class ApplicationContestResult(
    val contestId: ContestId,
    val contestName: String,
    val totalTasks: Int,
    val tasksSolved: Int,
    val submissionsCount: Int,
    val aiScoreAverage: Double?,
    val score: Double,
)
