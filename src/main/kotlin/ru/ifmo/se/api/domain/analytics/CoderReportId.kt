package ru.ifmo.se.api.domain.analytics

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class CoderReportId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): CoderReportId = CoderReportId(uuidV7())

        fun from(raw: String): CoderReportId = CoderReportId(UUID.fromString(raw))

        fun fromOrNull(raw: String): CoderReportId? = runCatching { CoderReportId(UUID.fromString(raw)) }.getOrNull()
    }
}
