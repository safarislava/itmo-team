package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class TeamNotFoundException(
    message: String = "Team not found.",
) : DomainNotFoundException(message)

class TeamBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)
