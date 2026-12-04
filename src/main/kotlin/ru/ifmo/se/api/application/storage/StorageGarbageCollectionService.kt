package ru.ifmo.se.api.application.storage

import org.springframework.stereotype.Service
import ru.ifmo.se.api.application.common.WriteDataAccess
import java.time.Duration
import java.time.Instant

@Service
class StorageGarbageCollectionService(
    private val targets: List<StorageCleanupTarget>,
) {
    @WriteDataAccess
    fun collectGarbage(gracePeriod: Duration) {
        val cutoff = Instant.now().minus(gracePeriod)
        targets.forEach { it.cleanup(cutoff) }
    }
}
