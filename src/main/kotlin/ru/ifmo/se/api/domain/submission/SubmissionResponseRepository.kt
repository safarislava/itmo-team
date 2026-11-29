package ru.ifmo.se.api.domain.submission

interface SubmissionResponseRepository {
    fun findById(submissionId: SubmissionId): SubmissionResponse?

    fun save(response: SubmissionResponse): SubmissionResponse

    fun delete(submissionId: SubmissionId)
}
