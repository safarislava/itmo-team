package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.PersonNotFoundException
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationNotFoundException
import ru.ifmo.se.api.domain.recruitment.ApplicationResponse
import ru.ifmo.se.api.domain.recruitment.ApplicationResponseId
import ru.ifmo.se.api.infrastructure.postgres.person.JpaPersonRepository

@Component
class ApplicationResponseEntityMapper(
    private val applicationRepository: JpaApplicationRepository,
    private val personRepository: JpaPersonRepository,
) {
    fun toDomain(entity: ApplicationResponseEntity): ApplicationResponse =
        ApplicationResponse(
            id = ApplicationResponseId(entity.id),
            applicationId = ApplicationId(entity.application.id),
            hrId = PersonId(entity.hr.id),
            motivation = entity.motivation,
            softSkills = entity.softSkills,
            petProjects = entity.petProjects,
            jobExp = entity.jobExp,
            hardSkills = entity.hardSkills,
            workFormat = entity.workFormat,
        )

    fun toEntity(domain: ApplicationResponse): ApplicationResponseEntity {
        val appEntity =
            applicationRepository.findById(domain.applicationId.value).orElseThrow {
                ApplicationNotFoundException()
            }
        val hrEntity =
            personRepository.findById(domain.hrId.value).orElseThrow {
                PersonNotFoundException()
            }
        return ApplicationResponseEntity(
            id = domain.id.value,
            application = appEntity,
            hr = hrEntity,
            motivation = domain.motivation,
            softSkills = domain.softSkills,
            petProjects = domain.petProjects,
            jobExp = domain.jobExp,
            hardSkills = domain.hardSkills,
            workFormat = domain.workFormat,
        )
    }
}
