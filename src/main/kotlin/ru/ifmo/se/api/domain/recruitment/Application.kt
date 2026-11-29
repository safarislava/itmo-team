package ru.ifmo.se.api.domain.recruitment

import ru.ifmo.se.api.domain.person.FormId
import ru.ifmo.se.api.domain.person.PersonId
import ru.ifmo.se.api.domain.person.ResumeId
import ru.ifmo.se.api.domain.vacancy.VacancyId

data class Application(
    val id: ApplicationId,
    val candidateId: PersonId,
    val vacancyId: VacancyId,
    val resumeId: ResumeId,
    val formId: FormId,
    val status: ApplicationStatus = ApplicationStatus.NEW,
)
