package ru.ifmo.se.api.domain.interview

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class InterviewFeedbackNotFoundException(
    message: String = "Interview feedback not found.",
) : DomainNotFoundException(message)

class InterviewFeedbackBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)
