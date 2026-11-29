package ru.ifmo.se.api.domain.submission

data class Language(
    val id: LanguageId,
    val name: String,
    val version: String,
    val sourceFilename: String,
    val compileCommand: String?,
    val runCommand: String,
)
