package ru.ifmo.se.api.application.interview

import ru.ifmo.se.api.domain.interview.InterviewStatus
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import java.time.Instant

data class ScheduleInterviewCommand(
    val applicationId: ApplicationId,
    val scheduledStart: Instant,
    val scheduledEnd: Instant,
)

data class UpdateInterviewStatusCommand(
    val status: InterviewStatus,
)
