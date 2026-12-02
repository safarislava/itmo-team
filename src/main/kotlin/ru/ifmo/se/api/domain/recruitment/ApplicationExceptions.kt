package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainConflictException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class ApplicationNotFoundException(
    message: String = "Application not found.",
) : DomainNotFoundException(message)

class ApplicationBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class ApplicationNoOfferException(
    message: String = "The application does not have an OFFER status.",
) : DomainConflictException(message)

class CandidateAlreadyEmployedException(
    message: String = "The candidate is already employed.",
) : DomainConflictException(message)

class VacancyNotOpenException(
    message: String = "The vacancy is not open.",
) : DomainConflictException(message)
