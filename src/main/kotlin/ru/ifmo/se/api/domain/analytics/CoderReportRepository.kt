package ru.ifmo.se.api.domain.analytics

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.person.PersonId
import java.time.LocalDate

interface CoderReportRepository {
    fun findById(id: CoderReportId): CoderReport?

    fun save(report: CoderReport): CoderReport

    fun findByCoderIdAndReportDateBetween(
        coderId: PersonId,
        from: LocalDate,
        to: LocalDate,
    ): List<CoderReport>
}
