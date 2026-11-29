package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.Skill
import ru.ifmo.se.api.domain.person.SkillId

@Component
class SkillEntityMapper {
    fun toDomain(entity: SkillEntity): Skill =
        Skill(
            id = SkillId(entity.id),
            name = entity.name,
            description = entity.description,
        )

    fun toEntity(domain: Skill): SkillEntity =
        SkillEntity(
            id = domain.id.value,
            name = domain.name,
            description = domain.description,
        )
}
