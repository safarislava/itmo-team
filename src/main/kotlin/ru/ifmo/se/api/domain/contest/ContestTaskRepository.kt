package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.task.Task
import ru.ifmo.se.api.domain.task.TaskId

interface ContestTaskRepository {
    fun findById(
        contestId: ContestId,
        taskId: TaskId,
    ): ContestTask?

    fun findByContestId(contestId: ContestId): List<ContestTask>

    fun findTasksByContestId(contestId: ContestId): List<Task>

    fun save(contestTask: ContestTask): ContestTask

    fun delete(
        contestId: ContestId,
        taskId: TaskId,
    )
}
