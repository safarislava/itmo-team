package ru.ifmo.se.api.infrastructure.postgres.interview

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface JpaInterviewRepository :
    JpaRepository<InterviewEntity, UUID>,
    JpaSpecificationExecutor<InterviewEntity> {
    @Modifying
    @Query(
        value = "CALL schedule_interview(:applicationId, :scheduledStart, :scheduledEnd)",
        nativeQuery = true,
    )
    fun scheduleInterview(
        @Param("applicationId") applicationId: UUID,
        @Param("scheduledStart") scheduledStart: Instant,
        @Param("scheduledEnd") scheduledEnd: Instant,
    )

    fun findByCandidateIdAndVacancyIdAndScheduledStartOrderByScheduledStartDesc(
        candidateId: UUID,
        vacancyId: UUID,
        scheduledStart: Instant,
    ): List<InterviewEntity>

    fun findFirstByCandidateIdAndVacancyIdOrderByScheduledStartDesc(
        candidateId: UUID,
        vacancyId: UUID,
    ): InterviewEntity?
}
