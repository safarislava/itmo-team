package ru.ifmo.se.api.presentation.interview

import ru.ifmo.se.api.domain.interview.InterviewStatus
import ru.ifmo.se.api.presentation.person.PersonSummaryResponse
import ru.ifmo.se.api.presentation.vacancy.VacancySummaryResponse
import java.time.Instant
import java.util.UUID

data class InterviewResponse(
    val id: UUID,
    val applicationId: UUID,
    val candidate: PersonSummaryResponse,
    val teamlead: PersonSummaryResponse,
    val vacancy: VacancySummaryResponse,
    val scheduledStart: Instant,
    val scheduledEnd: Instant,
    val status: InterviewStatus,
    val hasRecording: Boolean,
    val feedback: InterviewFeedbackResponse? = null,
)
