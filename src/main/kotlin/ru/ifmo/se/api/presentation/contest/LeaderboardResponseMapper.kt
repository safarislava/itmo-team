package ru.ifmo.se.api.presentation.contest

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.contest.LeaderboardEntry
import ru.ifmo.se.api.domain.person.PersonRole
import ru.ifmo.se.api.presentation.person.PersonSummaryResponse
import ru.ifmo.se.api.presentation.recruitment.ScoreMetricsResponseMapper

@Component
class LeaderboardResponseMapper(
    private val scoreMetricsResponseMapper: ScoreMetricsResponseMapper,
) {
    fun toResponse(entry: LeaderboardEntry): LeaderboardEntryResponse =
        LeaderboardEntryResponse(
            applicationId = entry.applicationId.value,
            candidate =
                PersonSummaryResponse(
                    id = entry.candidateId.value,
                    name = entry.candidateName,
                    role = PersonRole.CANDIDATE,
                ),
            resumeId = entry.resumeId.value,
            formId = entry.formId.value,
            status = entry.status,
            score = entry.score,
            scoreMetrics = entry.scoreMetrics?.let(scoreMetricsResponseMapper::toResponse),
        )
}
