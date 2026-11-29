package ru.ifmo.se.api.presentation.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.Form

@Component
class FormResponseMapper {
    fun toResponse(form: Form): FormResponse =
        FormResponse(
            id = form.id.value,
            university = form.university,
            motivation = form.motivation,
            petProjects = form.petProjects,
            jobExp = form.jobExp,
            workFormat = form.workFormat,
            skillIds = form.skillIds,
        )
}
