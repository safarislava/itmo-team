package ru.ifmo.se.api.application.task

import ru.ifmo.se.api.domain.task.TaskId
import ru.ifmo.se.api.domain.task.TestId

data class TestDetails(
    val id: TestId,
    val taskId: TaskId,
    val input: String,
    val output: String,
    val hidden: Boolean,
)
