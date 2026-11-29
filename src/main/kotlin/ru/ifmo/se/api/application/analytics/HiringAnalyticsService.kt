package ru.ifmo.se.api.application.analytics

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.ReadOnlyDataAccess
import ru.ifmo.se.api.domain.analytics.AnalyticsNotFoundException
import ru.ifmo.se.api.domain.analytics.HiringAnalyticsRepository
import ru.ifmo.se.api.domain.analytics.HiringStatistics
import ru.ifmo.se.api.domain.organization.CompanyRepository
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.organization.TeamRepository
import ru.ifmo.se.api.domain.person.Person
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
@ReadOnlyDataAccess
class HiringAnalyticsService(
    private val hiringAnalyticsRepository: HiringAnalyticsRepository,
    private val companyRepository: CompanyRepository,
    private val teamRepository: TeamRepository,
    private val hiringAnalyticsPolicy: HiringAnalyticsPolicy,
) {
    fun getHiringStatistics(
        caller: Person,
        from: LocalDate,
        to: LocalDate,
        teamId: TeamId?,
    ): HiringStatistics {
        hiringAnalyticsPolicy.checkInterval(from, to)

        val team =
            teamId?.let {
                teamRepository.findById(it) ?: throw AnalyticsNotFoundException("Team not found.")
            }

        hiringAnalyticsPolicy.checkCanView(caller, team)

        val companyId = caller.companyId!!
        companyRepository.findById(companyId)
            ?: throw AnalyticsNotFoundException("Company not found.")

        return hiringAnalyticsRepository.getHiringStatistics(
            from = from,
            to = to,
            companyId = companyId,
            teamId = teamId,
        )
    }
}
