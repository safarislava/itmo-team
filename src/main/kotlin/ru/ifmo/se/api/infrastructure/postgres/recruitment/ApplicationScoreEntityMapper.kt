package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationScore

@Component
class ApplicationScoreEntityMapper {
    fun toDomain(entity: ApplicationScoreEntity): ApplicationScore =
        ApplicationScore(
            applicationId = ApplicationId(entity.application.id),
            motivation = entity.motivation,
            softSkills = entity.softSkills,
            petProjects = entity.petProjects,
            jobExp = entity.jobExp,
            hardSkills = entity.hardSkills,
            workFormat = entity.workFormat,
        )
}
