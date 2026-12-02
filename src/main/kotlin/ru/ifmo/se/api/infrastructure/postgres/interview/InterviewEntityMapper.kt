package ru.ifmo.se.api.infrastructure.postgres.interview

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.interview.Interview
import ru.ifmo.se.api.domain.interview.InterviewId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.submission.LanguageId
import ru.ifmo.se.api.domain.vacancy.VacancyId

@Component
class InterviewEntityMapper {
    fun toDomain(entity: InterviewEntity): Interview =
        Interview(
            id = InterviewId(entity.id),
            candidateId = PersonId(entity.candidate.id),
            teamleadId = PersonId(entity.teamlead.id),
            vacancyId = VacancyId(entity.vacancy.id),
            videoS3key = entity.videoS3key,
            scheduledStart = entity.scheduledStart,
            scheduledEnd = entity.scheduledEnd,
            status = entity.status,
            extendedMinutes = entity.extendedMinutes.toInt(),
            languageId = entity.languageId?.let(::LanguageId),
            startedAt = entity.startedAt,
            endedAt = entity.endedAt,
            recordingStatus = entity.recordingStatus,
        )
}
