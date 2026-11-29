package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaApplicationScoreRepository : JpaRepository<ApplicationScoreEntity, UUID> {
    fun findByApplicationId(applicationId: UUID): ApplicationScoreEntity?
}
