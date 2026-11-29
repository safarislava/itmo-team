package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.recruitment.Application
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.vacancy.VacancyId

@Component
class ApplicationEntityMapper {
    fun toDomain(entity: ApplicationEntity): Application =
        Application(
            id = ApplicationId(entity.id),
            candidateId = PersonId(entity.candidate.id),
            vacancyId = VacancyId(entity.vacancy.id),
            resumeId = ResumeId(entity.resume.id),
            formId = FormId(entity.form.id),
            status = entity.status,
        )
}
