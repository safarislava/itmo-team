package ru.ifmo.se.api.domain.analytics

import ru.ifmo.se.api.domain.person.PersonId
import java.time.LocalDate

data class CoderReport(
    val id: CoderReportId,
    val coderId: PersonId?,
    val metrics: ActivityMetrics,
    val reportDate: LocalDate,
)
