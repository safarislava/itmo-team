package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainConflictException
import ru.ifmo.se.api.domain.common.DomainForbiddenException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class ContestNotFoundException(
    message: String = "Contest not found.",
) : DomainNotFoundException(message)

class ContestBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class ContestAlreadyStartedException(
    message: String = "The contest has already started.",
) : DomainConflictException(message)

class CandidateNotParticipantException(
    message: String = "The candidate does not participate in this contest.",
) : DomainForbiddenException(message)

class ContestNotRunningException(
    message: String = "The contest is not running.",
) : DomainConflictException(message)
