package ru.ifmo.se.api.domain.vacancy

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainConflictException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class VacancyNotFoundException(
    message: String = "Vacancy not found.",
) : DomainNotFoundException(message)

class VacancyBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class VacancyNotDraftException(
    message: String = "The vacancy is not a draft.",
) : DomainConflictException(message)

class VacancyClosedOrArchivedException(
    message: String = "The vacancy is closed or archived.",
) : DomainConflictException(message)

class VacancyInvalidTransitionException(
    message: String = "The transition is not allowed.",
) : DomainConflictException(message)

class VacancyNoContestAttachedException(
    message: String = "The vacancy has no contest attached.",
) : DomainConflictException(message)
