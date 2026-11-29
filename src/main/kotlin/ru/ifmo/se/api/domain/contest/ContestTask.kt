package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.task.TaskId

data class ContestTask(
    val contestId: ContestId,
    val taskId: TaskId,
    val maxAttempts: Int,
)
