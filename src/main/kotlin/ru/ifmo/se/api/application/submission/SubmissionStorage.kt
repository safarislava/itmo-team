package ru.ifmo.se.api.application.submission

interface SubmissionStorage {
    fun storeSnapshot(bytes: ByteArray): String

    fun loadSnapshot(s3key: String): ByteArray
}
