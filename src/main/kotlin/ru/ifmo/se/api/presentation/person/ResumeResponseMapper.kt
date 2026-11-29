package ru.ifmo.se.api.presentation.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.Resume

@Component
class ResumeResponseMapper {
    fun toResponse(resume: Resume): ResumeResponse =
        ResumeResponse(
            id = resume.id.value,
            filename = resume.filename,
        )
}
