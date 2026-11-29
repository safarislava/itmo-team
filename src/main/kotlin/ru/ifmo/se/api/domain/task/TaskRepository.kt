package ru.ifmo.se.api.domain.task

import ru.ifmo.se.api.domain.common.PageQuery
import ru.ifmo.se.api.domain.common.PageResult

interface TaskRepository {
    fun findById(id: TaskId): Task?

    fun findAll(
        filter: TaskFilter,
        pageQuery: PageQuery,
    ): PageResult<Task>

    fun save(task: Task): Task

    fun delete(id: TaskId)
}
