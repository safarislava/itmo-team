package ru.ifmo.se.api.infrastructure.postgres.interview

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.interview.InterviewFeedback
import ru.ifmo.se.api.domain.interview.InterviewFeedbackId
import ru.ifmo.se.api.domain.interview.InterviewId

@Component
class InterviewFeedbackEntityMapper {
    fun toDomain(entity: InterviewFeedbackEntity): InterviewFeedback =
        InterviewFeedback(
            id = InterviewFeedbackId(entity.id),
            interviewId = InterviewId(entity.interview.id),
            review = entity.review,
            score = entity.score,
            decision = entity.decision,
        )
}
