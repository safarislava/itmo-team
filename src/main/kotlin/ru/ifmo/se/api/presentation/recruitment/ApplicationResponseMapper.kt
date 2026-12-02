package ru.ifmo.se.api.presentation.recruitment

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.recruitment.ApplicationDetails
import ru.ifmo.se.api.presentation.person.FormResponseMapper
import ru.ifmo.se.api.presentation.person.ResumeResponseMapper

@Component
class ApplicationResponseMapper(
    private val formResponseMapper: FormResponseMapper,
    private val resumeResponseMapper: ResumeResponseMapper,
) {
    fun toResponse(details: ApplicationDetails): ApplicationResponse =
        ApplicationResponse(
            id = details.application.id.value,
            candidateId = details.application.candidateId.value,
            vacancyId = details.application.vacancyId.value,
            resume = resumeResponseMapper.toResponse(details.resume),
            form = formResponseMapper.toResponse(details.form),
            status = details.application.status,
            contestResults =
                details.contestResults.map {
                    ApplicationContestResultResponse(
                        contestId = it.contestId.value,
                        contestName = it.contestName,
                        totalTasks = it.totalTasks,
                        tasksSolved = it.tasksSolved,
                        submissionsCount = it.submissionsCount,
                        aiScoreAverage = it.aiScoreAverage,
                        score = it.score,
                    )
                },
        )
}
