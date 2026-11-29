package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.UUID

interface JpaApplicationReservationRepository : JpaRepository<ApplicationReservationEntity, UUID> {
    fun findByApplicationId(applicationId: UUID): ApplicationReservationEntity?

    fun deleteByApplicationId(applicationId: UUID)

    fun deleteByExpiresAtBefore(now: Instant): Int
}
