package ru.ifmo.se.api.presentation.task

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.task.TestDetails

@Component
class TestResponseMapper {
    fun toResponse(details: TestDetails): TestResponse =
        TestResponse(
            id = details.id.value,
            taskId = details.taskId.value,
            input = details.input,
            output = details.output,
            hidden = details.hidden,
        )
}
