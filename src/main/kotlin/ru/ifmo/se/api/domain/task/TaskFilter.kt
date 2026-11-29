package ru.ifmo.se.api.domain.task

import ru.ifmo.se.api.domain.person.PersonId

data class TaskFilter(
    val search: String? = null,
    val authorId: PersonId? = null,
)
