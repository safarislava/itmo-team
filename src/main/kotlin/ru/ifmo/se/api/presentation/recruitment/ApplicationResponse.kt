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
    val contestResults: List<ApplicationContestResultResponse> = emptyList(),
)

data class ApplicationContestResultResponse(
    val contestId: UUID,
    val contestName: String,
    val totalTasks: Int,
    val tasksSolved: Int,
    val submissionsCount: Int,
    val aiScoreAverage: Double?,
    val score: Double,
)
