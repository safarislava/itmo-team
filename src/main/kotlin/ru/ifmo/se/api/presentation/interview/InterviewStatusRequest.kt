package ru.ifmo.se.api.presentation.interview

import ru.ifmo.se.api.domain.interview.InterviewStatus

data class InterviewStatusRequest(
    val status: InterviewStatus,
)
