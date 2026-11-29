package ru.ifmo.se.api.application.submission

import org.springframework.stereotype.Service
import ru.ifmo.se.api.application.common.WriteDataAccess
import ru.ifmo.se.api.domain.submission.SubmissionRepository

@Service
class SubmissionQueueReconcileService(
    private val submissionRepository: SubmissionRepository,
    private val submissionQueue: SubmissionQueue,
) {
    @WriteDataAccess
    fun reconcile(batchSize: Int): Int {
        val queuedIds = submissionRepository.findQueued(batchSize)
        return submissionQueue.enqueueMissing(queuedIds)
    }
}
