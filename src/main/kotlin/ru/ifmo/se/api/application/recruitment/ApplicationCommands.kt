package ru.ifmo.se.api.application.recruitment

import ru.ifmo.se.api.application.person.CreateFormCommand
import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.domain.vacancy.VacancyId

data class CreateApplicationCommand(
    val vacancyId: VacancyId,
    val resumeId: ResumeId,
    val formId: FormId? = null,
    val inlineForm: CreateFormCommand? = null,
    val personalDataConsent: Boolean,
)

data class UpdateApplicationStatusCommand(
    val status: ApplicationStatus,
)

data class HireCandidateCommand(
    val applicationId: ru.ifmo.se.api.domain.recruitment.ApplicationId,
    val closeVacancy: Boolean = false,
)
