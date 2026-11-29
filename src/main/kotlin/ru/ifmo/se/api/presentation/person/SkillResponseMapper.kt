package ru.ifmo.se.api.presentation.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.Skill

@Component
class SkillResponseMapper {
    fun toResponse(domain: Skill): SkillResponse =
        SkillResponse(
            id = domain.id.value,
            name = domain.name,
            description = domain.description,
        )
}
