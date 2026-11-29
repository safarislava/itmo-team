package ru.ifmo.se.api.presentation.interview

import ru.ifmo.se.api.domain.interview.InterviewDecision
import java.util.UUID

data class InterviewFeedbackResponse(
    val id: UUID,
    val review: String,
    val score: Short,
    val decision: InterviewDecision,
)
