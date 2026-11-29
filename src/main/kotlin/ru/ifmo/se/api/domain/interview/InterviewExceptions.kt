package ru.ifmo.se.api.domain.interview

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class InterviewNotFoundException(
    message: String = "Interview not found.",
) : DomainNotFoundException(message)

class InterviewBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class InterviewRecordingNotFoundException(
    message: String = "Interview recording not available.",
) : DomainNotFoundException(message)
