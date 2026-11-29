package ru.ifmo.se.api.infrastructure.postgres.person

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.Resume
import ru.ifmo.se.api.domain.person.ResumeId

@Component
class ResumeEntityMapper {
    fun toDomain(entity: ResumeEntity): Resume =
        Resume(
            id = ResumeId(entity.id),
            candidateId = PersonId(entity.candidateId),
            s3key = entity.s3key,
            filename = entity.filename,
        )

    fun toEntity(resume: Resume): ResumeEntity =
        ResumeEntity(
            id = resume.id.value,
            candidateId = resume.candidateId.value,
            s3key = resume.s3key,
            filename = resume.filename,
        )
}
