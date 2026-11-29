package ru.ifmo.se.api.domain.task

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class TestNotFoundException(
    message: String = "Test not found.",
) : DomainNotFoundException(message)

class TestBadRequestException(
    message: String = "The archive is malformed or a file has no pair.",
) : DomainBadRequestException(message)
