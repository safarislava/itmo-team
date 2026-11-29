package ru.ifmo.se.api.domain.submission

enum class SubmissionVerdict {
    OK,
    WRONG_ANSWER,
    TIME_LIMIT,
    MEMORY_LIMIT,
    RUNTIME_ERROR,
    COMPILATION_ERROR,
}
