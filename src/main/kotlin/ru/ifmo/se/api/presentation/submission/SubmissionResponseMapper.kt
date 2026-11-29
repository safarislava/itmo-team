package ru.ifmo.se.api.presentation.submission

import org.springframework.stereotype.Component
import ru.ifmo.se.api.application.submission.SubmissionDetails
import ru.ifmo.se.api.domain.person.Person
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.presentation.person.PersonResponseMapper

@Component
class SubmissionResponseMapper(
    private val personResponseMapper: PersonResponseMapper,
    private val languageResponseMapper: LanguageResponseMapper,
) {
    fun toResponse(
        details: SubmissionDetails,
        caller: Person,
    ): SubmissionResponse =
        SubmissionResponse(
            id = details.submission.id.value,
            sender = personResponseMapper.toSummaryResponse(details.sender),
            contestId = details.submission.contestId.value,
            taskId = details.submission.taskId.value,
            language = languageResponseMapper.toResponse(details.language),
            status = details.submission.status,
            attempt = details.submission.attempt,
            aiScore = if (caller.role == PersonRole.CANDIDATE) null else details.submission.aiScore,
            submittedAt = details.submission.submittedAt,
            result =
                details.submission.response?.let {
                    SubmissionResultResponse(
                        verdict = it.verdict,
                        executionTime = it.executionTime,
                        memoryUsed = it.memoryUsed,
                    )
                },
        )
}
