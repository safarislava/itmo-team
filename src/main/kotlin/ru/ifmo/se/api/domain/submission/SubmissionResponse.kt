package ru.ifmo.se.api.domain.submission

data class SubmissionResponse(
    val submissionId: SubmissionId,
    val verdict: SubmissionVerdict?,
    val executionTime: Int?,
    val memoryUsed: Int?,
    val runnerServerId: RunnerServerId?,
)
