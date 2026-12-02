package ru.ifmo.se.api.presentation.interview

import ru.ifmo.se.api.domain.interview.InterviewStatus
import ru.ifmo.se.api.domain.interview.RecordingStatus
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
    val extendedMinutes: Int,
    val status: InterviewStatus,
    val languageId: UUID?,
    val startedAt: Instant?,
    val endedAt: Instant?,
    val recordingStatus: RecordingStatus,
    val feedback: InterviewFeedbackResponse? = null,
)
