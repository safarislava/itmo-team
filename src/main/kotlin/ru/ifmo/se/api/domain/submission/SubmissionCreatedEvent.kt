package ru.ifmo.se.api.domain.submission

data class SubmissionCreatedEvent(
    val submissionId: SubmissionId,
    val sourceCode: String,
    val languageName: String,
)
