package ru.ifmo.se.api.domain.person

interface FormRepository {
    fun findById(id: FormId): Form?

    fun save(form: Form): Form

    fun delete(form: Form)
}
