package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class CompanyNotFoundException(
    message: String = "Company not found.",
) : DomainNotFoundException(message)

class CompanyBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)
