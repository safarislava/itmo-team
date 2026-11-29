package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class TeamId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): TeamId = TeamId(uuidV7())

        fun from(raw: String): TeamId = TeamId(UUID.fromString(raw))

        fun fromOrNull(raw: String): TeamId? = runCatching { TeamId(UUID.fromString(raw)) }.getOrNull()
    }
}
