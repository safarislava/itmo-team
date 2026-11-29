package ru.ifmo.se.api.infrastructure.postgres.analytics

import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.analytics.HiringAnalyticsRepository
import ru.ifmo.se.api.domain.analytics.HiringApplicationsMetrics
import ru.ifmo.se.api.domain.analytics.HiringStatistics
import ru.ifmo.se.api.domain.organization.CompanyId
import ru.ifmo.se.api.domain.organization.TeamId
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyStatus
import ru.ifmo.se.api.infrastructure.postgres.recruitment.JpaApplicationRepository
import ru.ifmo.se.api.infrastructure.postgres.vacancy.JpaVacancyRepository
import java.time.LocalDate
import java.time.ZoneId

@Repository
class HiringAnalyticsRepositoryImpl(
    private val jpaVacancyRepository: JpaVacancyRepository,
    private val jpaApplicationRepository: JpaApplicationRepository,
) : HiringAnalyticsRepository {
    @Cacheable(
        value = ["hiring_statistics"],
        key = "(#companyId ?: 'all') + ':' + (#teamId ?: 'all') + ':' + #from + ':' + #to",
        condition = "#to.isBefore(T(java.time.LocalDate).now(T(java.time.ZoneId).of('Europe/Moscow')))",
    )
    override fun getHiringStatistics(
        from: LocalDate,
        to: LocalDate,
        companyId: CompanyId?,
        teamId: TeamId?,
    ): HiringStatistics {
        val fromInstant = from.atStartOfDay(ZONE_MOSCOW).toInstant()
        val toExclusiveInstant = to.plusDays(1).atStartOfDay(ZONE_MOSCOW).toInstant()

        val openVacancies =
            when {
                teamId != null -> {
                    jpaVacancyRepository
                        .countByTeamIdAndStatusAndCreatedAtLessThan(
                            teamId.value,
                            VacancyStatus.OPEN,
                            toExclusiveInstant,
                        ).toInt()
                }

                companyId != null -> {
                    jpaVacancyRepository
                        .countByTeamCompanyIdAndStatusAndCreatedAtLessThan(
                            companyId.value,
                            VacancyStatus.OPEN,
                            toExclusiveInstant,
                        ).toInt()
                }

                else -> {
                    jpaVacancyRepository
                        .countByStatusAndCreatedAtLessThan(
                            VacancyStatus.OPEN,
                            toExclusiveInstant,
                        ).toInt()
                }
            }

        val closedVacancies =
            when {
                teamId != null -> {
                    jpaVacancyRepository
                        .countByTeamIdAndClosedAtGreaterThanEqualAndClosedAtLessThan(
                            teamId.value,
                            fromInstant,
                            toExclusiveInstant,
                        ).toInt()
                }

                companyId != null -> {
                    jpaVacancyRepository
                        .countByTeamCompanyIdAndClosedAtGreaterThanEqualAndClosedAtLessThan(
                            companyId.value,
                            fromInstant,
                            toExclusiveInstant,
                        ).toInt()
                }

                else -> {
                    jpaVacancyRepository
                        .countByClosedAtGreaterThanEqualAndClosedAtLessThan(
                            fromInstant,
                            toExclusiveInstant,
                        ).toInt()
                }
            }

        val applications =
            when {
                teamId != null -> jpaApplicationRepository.findAllByVacancyTeamId(teamId.value)
                companyId != null -> jpaApplicationRepository.findAllByVacancyTeamCompanyId(companyId.value)
                else -> jpaApplicationRepository.findAll()
            }

        val totalApplications = applications.size
        val byStatus = ApplicationStatus.entries.associateWith { status -> applications.count { it.status == status } }

        return HiringStatistics(
            from = from,
            to = to,
            openVacancies = openVacancies,
            closedVacancies = closedVacancies,
            applications =
                HiringApplicationsMetrics(
                    total = totalApplications,
                    byStatus = byStatus,
                ),
        )
    }

    companion object {
        private val ZONE_MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
    }
}
