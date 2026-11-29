package ru.ifmo.se.api.domain.task

import ru.ifmo.se.api.domain.person.PersonId

data class Task(
    val id: TaskId,
    val authorId: PersonId,
    val name: String,
    val description: String?,
    val timeLimit: Int,
    val memoryLimit: Int,
)
