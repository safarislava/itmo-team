package ru.ifmo.se.api.domain.submission

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class LanguageNotFoundException(
    message: String = "Language not found.",
) : DomainNotFoundException(message)

class LanguageBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)
