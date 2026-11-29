package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class ApplicationResponseId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): ApplicationResponseId = ApplicationResponseId(uuidV7())

        fun from(raw: String): ApplicationResponseId = ApplicationResponseId(UUID.fromString(raw))

        fun fromOrNull(raw: String): ApplicationResponseId? = runCatching { ApplicationResponseId(UUID.fromString(raw)) }.getOrNull()
    }
}
