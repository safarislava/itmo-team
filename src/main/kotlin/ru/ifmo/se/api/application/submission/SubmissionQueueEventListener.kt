package ru.ifmo.se.api.application.submission

import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import ru.ifmo.se.api.domain.submission.SubmissionCreatedEvent

@Component
class SubmissionQueueEventListener(
    private val submissionQueue: SubmissionQueue,
) {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onSubmissionCreated(event: SubmissionCreatedEvent) {
        runCatching {
            submissionQueue.enqueue(event.submissionId)
        }
    }
}
