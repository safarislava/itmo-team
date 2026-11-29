package ru.ifmo.se.api.domain.contest

import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.recruitment.ApplicationId
import ru.ifmo.se.api.domain.recruitment.ApplicationScore
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyId

data class LeaderboardEntry(
    val applicationId: ApplicationId,
    val candidateId: PersonId,
    val candidateName: String,
    val vacancyId: VacancyId,
    val resumeId: ResumeId,
    val formId: FormId,
    val status: ApplicationStatus,
    val score: Double,
    val scoreMetrics: ApplicationScore? = null,
)
