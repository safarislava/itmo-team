package ru.ifmo.se.api.domain.vacancy

import ru.ifmo.se.api.domain.common.DomainConflictException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class VacancyContestAlreadyStartedException(
    message: String = "The contest has already started.",
) : DomainConflictException(message)

class VacancyContestNotFoundException(
    message: String = "Contest is not attached to this vacancy.",
) : DomainNotFoundException(message)
