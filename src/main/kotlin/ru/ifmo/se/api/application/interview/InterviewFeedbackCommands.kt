@file:Suppress("ktlint:standard:filename")

package ru.ifmo.se.api.application.interview

import ru.ifmo.se.api.domain.interview.InterviewDecision

data class SaveInterviewFeedbackCommand(
    val review: String,
    val score: Short,
    val decision: InterviewDecision,
)
