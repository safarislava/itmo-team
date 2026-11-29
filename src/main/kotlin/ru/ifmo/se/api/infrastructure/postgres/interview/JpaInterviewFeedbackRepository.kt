package ru.ifmo.se.api.infrastructure.postgres.interview

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaInterviewFeedbackRepository : JpaRepository<InterviewFeedbackEntity, UUID> {
    fun findByInterviewId(interviewId: UUID): InterviewFeedbackEntity?
}
