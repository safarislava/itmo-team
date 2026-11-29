package ru.ifmo.se.api.domain.analytics

import ru.ifmo.se.api.domain.common.DomainBadRequestException
import ru.ifmo.se.api.domain.common.DomainNotFoundException

class AnalyticsBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class AnalyticsNotFoundException(
    message: String = "Resource not found.",
) : DomainNotFoundException(message)
