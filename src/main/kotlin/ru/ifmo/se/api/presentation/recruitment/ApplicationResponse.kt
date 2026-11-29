package ru.ifmo.se.api.presentation.recruitment

import ru.ifmo.se.api.domain.recruitment.ApplicationStatus
import ru.ifmo.se.api.presentation.person.FormResponse
import ru.ifmo.se.api.presentation.person.ResumeResponse
import java.util.UUID

data class ApplicationResponse(
    val id: UUID,
    val candidateId: UUID,
    val vacancyId: UUID,
    val resume: ResumeResponse,
    val form: FormResponse,
    val status: ApplicationStatus,
)
