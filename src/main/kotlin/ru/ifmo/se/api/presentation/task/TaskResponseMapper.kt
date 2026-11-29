package ru.ifmo.se.api.presentation.task

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.task.TaskDetails
import ru.ifmo.se.api.presentation.person.PersonResponseMapper

@Component
class TaskResponseMapper(
    private val personResponseMapper: PersonResponseMapper,
) {
    fun toResponse(details: TaskDetails): TaskResponse =
        TaskResponse(
            id = details.task.id.value,
            name = details.task.name,
            description = details.task.description,
            timeLimit = details.task.timeLimit,
            memoryLimit = details.task.memoryLimit,
            author = personResponseMapper.toSummaryResponse(details.author),
        )
}
