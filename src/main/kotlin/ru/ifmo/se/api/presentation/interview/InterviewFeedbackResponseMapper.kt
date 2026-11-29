package ru.ifmo.se.api.presentation.interview

import org.springframework.stereotype.Component
import ru.ifmo.se.api.domain.interview.InterviewFeedback

@Component
class InterviewFeedbackResponseMapper {
    fun toResponse(feedback: InterviewFeedback): InterviewFeedbackResponse =
        InterviewFeedbackResponse(
            id = feedback.id.value,
            review = feedback.review,
            score = feedback.score,
            decision = feedback.decision,
        )
}
