package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class ApplicationNotFoundException(
    message: String = "Application not found.",
) : DomainNotFoundException(message)

class ApplicationBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)
