package ru.ifmo.se.api.domain.interview

import ru.ifmo.se.api.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class InterviewFeedbackId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): InterviewFeedbackId = InterviewFeedbackId(uuidV7())

        fun from(raw: String): InterviewFeedbackId = InterviewFeedbackId(UUID.fromString(raw))

        fun fromOrNull(raw: String): InterviewFeedbackId? = runCatching { InterviewFeedbackId(UUID.fromString(raw)) }.getOrNull()
    }
}
