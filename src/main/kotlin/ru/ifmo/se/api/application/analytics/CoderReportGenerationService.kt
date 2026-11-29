package ru.ifmo.se.api.application.analytics

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.analytics.ActivityMetrics
import ru.ifmo.se.api.domain.analytics.CoderReport
import ru.ifmo.se.api.domain.analytics.CoderReportId
import ru.ifmo.se.api.domain.analytics.CoderReportRepository
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.PersonRepository
import ru.ifmo.se.api.domain.person.PersonRole
import java.time.LocalDate
import java.time.ZoneId

@Service
@WriteDataAccess
class CoderReportGenerationService(
    private val personRepository: PersonRepository,
    private val coderReportRepository: CoderReportRepository,
    private val gitHubActivityProvider: GitHubActivityProvider,
    private val taskQueue: CoderReportTaskQueue,
) {
    @Transactional
    fun generateReportForCoder(
        coderId: PersonId,
        date: LocalDate,
    ): CoderReport? {
        val dev = personRepository.findById(coderId) ?: return null

        val metrics =
            dev.githubUsername?.takeIf { it.isNotBlank() }?.let { username ->
                runCatching {
                    gitHubActivityProvider.fetchDailyActivity(username, date)
                }.getOrElse {
                    ActivityMetrics.ZERO
                }
            } ?: ActivityMetrics.ZERO

        val report =
            CoderReport(
                id = CoderReportId.generate(),
                coderId = dev.id,
                metrics = metrics,
                reportDate = date,
            )
        return coderReportRepository.save(report)
    }

    @Transactional
    fun enqueueDailyReports(date: LocalDate): Int {
        val devs = personRepository.findAllByRole(PersonRole.DEVELOPER)
        val tasks = devs.map { dev -> CoderReportTask(dev.id, date) }
        return taskQueue.enqueueAll(tasks)
    }

    @Transactional
    fun reconcileMissingReports(lookbackDays: Long): Int {
        val today = LocalDate.now(ZONE_MOSCOW)
        val missing =
            coderReportRepository.findMissingReportDatesBetween(
                from = today.minusDays(lookbackDays),
                to = today.minusDays(1),
            )
        val tasks = missing.map { (coderId, date) -> CoderReportTask(coderId, date) }
        return taskQueue.enqueueAll(tasks)
    }

    companion object {
        val ZONE_MOSCOW: ZoneId = ZoneId.of("Europe/Moscow")
    }
}
