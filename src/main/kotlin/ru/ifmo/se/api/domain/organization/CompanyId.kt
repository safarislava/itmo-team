package ru.ifmo.se.api.domain.organization

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class CompanyId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): CompanyId = CompanyId(uuidV7())

        fun from(raw: String): CompanyId = CompanyId(UUID.fromString(raw))

        fun fromOrNull(raw: String): CompanyId? = runCatching { CompanyId(UUID.fromString(raw)) }.getOrNull()
    }
}
