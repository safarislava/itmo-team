package ru.ifmo.se.api.domain.analytics

import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import java.time.LocalDate

interface HiringAnalyticsRepository {
    fun getHiringStatistics(
        from: LocalDate,
        to: LocalDate,
        companyId: CompanyId?,
        teamId: TeamId?,
    ): HiringStatistics
}
