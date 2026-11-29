package ru.ifmo.se.api.domain.person

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainConflictException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class FormNotFoundException(
    message: String = "Form not found.",
) : DomainNotFoundException(message)

class FormBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class FormLockedException(
    message: String = "Form cannot be updated because it is linked to an application under review.",
) : DomainConflictException(message)
