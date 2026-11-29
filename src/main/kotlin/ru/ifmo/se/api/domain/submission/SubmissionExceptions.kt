package ru.ifmo.se.api.domain.submission

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainConflictException
import ru.ifmo.se.api.domain.common.DomainNotFoundException
import ru.ifmo.se.api.domain.common.DomainPayloadTooLargeException

class SubmissionNotFoundException(
    message: String = "Submission not found.",
) : DomainNotFoundException(message)

class SubmissionBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class SubmissionPayloadTooLargeException(
    message: String = "Source code exceeds the size limit of 2 MB.",
) : DomainPayloadTooLargeException(message)

class SubmissionAttemptsExhaustedException(
    message: String = "The attempts for the task are exhausted.",
) : DomainConflictException(message)
