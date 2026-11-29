package ru.ifmo.se.api.application.submission

import ru.ifmo.se.api.domain.submission.SubmissionId

interface SubmissionQueue {
    fun enqueue(submissionId: SubmissionId)

    fun enqueueMissing(submissionIds: List<SubmissionId>): Int
}
