package ru.ifmo.se.api.domain.submission

interface LanguageRepository {
    fun findById(id: LanguageId): Language?

    fun findAllById(ids: Iterable<LanguageId>): List<Language>

    fun findAll(): List<Language>

    fun save(language: Language): Language

    fun delete(id: LanguageId)
}
