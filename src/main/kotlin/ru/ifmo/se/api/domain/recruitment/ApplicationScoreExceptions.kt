package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.common.DomainNotFoundException

class ApplicationScoreExceptions(
    message: String = "Application score not found.",
) : DomainNotFoundException(message)
