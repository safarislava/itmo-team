package ru.ifmo.se.api.domain.vacancy

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class VacancyId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): VacancyId = VacancyId(uuidV7())

        fun from(raw: String): VacancyId = VacancyId(UUID.fromString(raw))

        fun fromOrNull(raw: String): VacancyId? = runCatching { VacancyId(UUID.fromString(raw)) }.getOrNull()
    }
}
