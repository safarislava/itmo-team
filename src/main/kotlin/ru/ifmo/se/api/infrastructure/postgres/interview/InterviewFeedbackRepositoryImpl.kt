package ru.ifmo.se.api.infrastructure.postgres.interview

import org.springframework.stereotype.Repository
import ru.ifmo.se.api.domain.interview.InterviewFeedback
import ru.ifmo.se.api.domain.interview.InterviewFeedbackRepository
import ru.ifmo.se.api.domain.interview.InterviewId

@Repository
class InterviewFeedbackRepositoryImpl(
    private val repo: JpaInterviewFeedbackRepository,
    private val interviewRepo: JpaInterviewRepository,
    private val mapper: InterviewFeedbackEntityMapper,
) : InterviewFeedbackRepository {
    override fun findByInterviewId(interviewId: InterviewId): InterviewFeedback? =
        repo.findByInterviewId(interviewId.value)?.let(mapper::toDomain)

    override fun save(feedback: InterviewFeedback): InterviewFeedback {
        val existing = repo.findByInterviewId(feedback.interviewId.value)
        val entity =
            if (existing != null) {
                existing.review = feedback.review
                existing.score = feedback.score
                existing.decision = feedback.decision
                existing
            } else {
                val interview = interviewRepo.findById(feedback.interviewId.value).orElseThrow()
                InterviewFeedbackEntity(
                    id = feedback.id.value,
                    interview = interview,
                    review = feedback.review,
                    score = feedback.score,
                    decision = feedback.decision,
                )
            }
        return mapper.toDomain(repo.save(entity))
    }
}
