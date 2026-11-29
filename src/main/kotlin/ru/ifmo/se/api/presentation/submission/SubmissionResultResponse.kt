package ru.ifmo.se.api.presentation.submission

import ru.ifmo.se.api.domain.submission.SubmissionVerdict

data class SubmissionResultResponse(
    val verdict: SubmissionVerdict?,
    val executionTime: Int?,
    val memoryUsed: Int?,
)
