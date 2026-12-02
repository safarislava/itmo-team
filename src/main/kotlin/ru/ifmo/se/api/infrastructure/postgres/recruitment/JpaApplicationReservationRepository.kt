package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface JpaApplicationReservationRepository : JpaRepository<ApplicationReservationEntity, UUID> {
    fun findByApplicationId(applicationId: UUID): ApplicationReservationEntity?

    @Modifying
    @Query("DELETE FROM ApplicationReservationEntity r WHERE r.applicationId = :applicationId")
    fun deleteByApplicationId(applicationId: UUID)

    fun deleteByExpiresAtBefore(now: Instant): Int
}
