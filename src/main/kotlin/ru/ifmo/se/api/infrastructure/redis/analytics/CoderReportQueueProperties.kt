package ru.ifmo.se.api.infrastructure.redis.analytics

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.coder-report-queue")
data class CoderReportQueueProperties(
    val consumerGroup: String,
    val batchSize: Int,
    val pollTimeoutMs: Long,
    val claimIdleMs: Long,
    val reconcile: ReconcileProperties,
) {
    data class ReconcileProperties(
        val enabled: Boolean,
        val delayMs: Long,
        val lookbackDays: Long,
    )
}
