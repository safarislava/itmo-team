package ru.ifmo.se.api.infrastructure.scheduling

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.analytics.CoderReportGenerationService
import ru.ifmo.se.api.application.analytics.CoderReportGenerationService.Companion.ZONE_MOSCOW
import ru.ifmo.se.api.infrastructure.redis.analytics.CoderReportQueueProperties
import java.time.LocalDate

@Component
class CoderReportScheduler(
    private val coderReportGenerationService: CoderReportGenerationService,
    private val properties: CoderReportQueueProperties,
) {
    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Moscow")
    @SchedulerLock(
        name = "CoderReportScheduler_generateDailyCoderReports",
        lockAtMostFor = "PT30M",
        lockAtLeastFor = "PT5M",
    )
    fun generateDailyCoderReports() {
        coderReportGenerationService.enqueueDailyReports(LocalDate.now(ZONE_MOSCOW).minusDays(1))
    }

    @Scheduled(fixedDelayString = "\${app.coder-report-queue.reconcile.delay-ms}")
    @ConditionalOnProperty(
        name = ["app.coder-report-queue.reconcile.enabled"],
        havingValue = "true",
    )
    @SchedulerLock(
        name = "CoderReportScheduler_reconcileMissingReports",
        lockAtMostFor = "PT30M",
        lockAtLeastFor = "PT5M",
    )
    fun reconcileMissingReports() {
        coderReportGenerationService.reconcileMissingReports(properties.reconcile.lookbackDays)
    }
}
