package ru.ifmo.se.api.domain.interview

import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.submission.LanguageId
import ru.ifmo.se.api.domain.vacancy.VacancyId
import java.time.Instant

data class Interview(
    val id: InterviewId,
    val candidateId: PersonId,
    val teamleadId: PersonId,
    val vacancyId: VacancyId,
    val videoS3key: String? = null,
    val scheduledStart: Instant,
    val scheduledEnd: Instant,
    val status: InterviewStatus = InterviewStatus.SCHEDULED,
    val extendedMinutes: Int = 0,
    val languageId: LanguageId? = null,
    val startedAt: Instant? = null,
    val endedAt: Instant? = null,
    val recordingStatus: RecordingStatus = RecordingStatus.NONE,
)
