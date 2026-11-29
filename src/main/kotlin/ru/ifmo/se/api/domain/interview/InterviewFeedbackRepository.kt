package ru.ifmo.se.api.domain.interview

interface InterviewFeedbackRepository {
    fun findByInterviewId(interviewId: InterviewId): InterviewFeedback?

    fun save(feedback: InterviewFeedback): InterviewFeedback
}
