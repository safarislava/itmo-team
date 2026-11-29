package ru.ifmo.se.api.infrastructure.postgres.analytics

import java.time.LocalDate
import java.util.UUID

interface MissingCoderReportDateProjection {
    val coderId: UUID
    val reportDate: LocalDate
}
