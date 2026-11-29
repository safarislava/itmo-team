package ru.ifmo.se.api.application.task

import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.task.Task

data class TaskDetails(
    val task: Task,
    val author: Person,
)
