package ru.ifmo.se.api.domain.person

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class PersonNotFoundException(
    message: String = "Person not found.",
) : DomainNotFoundException(message)

class PersonBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class InvalidCurrentPasswordException(
    message: String = "The current password is wrong or the new one failed validation.",
) : DomainBadRequestException(message)
