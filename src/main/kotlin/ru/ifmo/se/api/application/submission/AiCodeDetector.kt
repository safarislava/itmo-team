package ru.ifmo.se.api.application.submission

interface AiCodeDetector {
    fun detect(
        sourceCode: String,
        languageName: String,
    ): Short?
}
