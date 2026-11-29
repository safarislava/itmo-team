package ru.ifmo.se.api.domain.task

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class TaskId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): TaskId = TaskId(uuidV7())

        fun from(raw: String): TaskId = TaskId(UUID.fromString(raw))

        fun fromOrNull(raw: String): TaskId? = runCatching { TaskId(UUID.fromString(raw)) }.getOrNull()
    }
}
