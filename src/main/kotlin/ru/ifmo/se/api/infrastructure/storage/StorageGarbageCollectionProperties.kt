package ru.ifmo.se.api.infrastructure.storage

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "app.storage.gc")
data class StorageGarbageCollectionProperties(
    val enabled: Boolean,
    val cron: String,
    val gracePeriod: Duration,
    val batchSize: Int,
)
