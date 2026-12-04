package ru.ifmo.se.api.infrastructure.scheduling

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.storage.StorageGarbageCollectionService
import ru.ifmo.se.api.infrastructure.storage.StorageGarbageCollectionProperties

@Component
@ConditionalOnProperty(
    name = ["app.storage.gc.enabled"],
    havingValue = "true",
)
class StorageGarbageCollectionScheduler(
    private val garbageCollectionService: StorageGarbageCollectionService,
    private val properties: StorageGarbageCollectionProperties,
) {
    @Scheduled(cron = "\${app.storage.gc.cron}", zone = "Europe/Moscow")
    @SchedulerLock(
        name = "StorageGarbageCollectionScheduler_collectGarbage",
        lockAtMostFor = "PT30M",
        lockAtLeastFor = "PT5M",
    )
    fun collectGarbage() {
        garbageCollectionService.collectGarbage(properties.gracePeriod)
    }
}
