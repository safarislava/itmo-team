package ru.ifmo.se.api.infrastructure.postgres.analytics

import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate
import java.util.UUID

interface JpaCoderReportRepository : JpaRepository<CoderReportEntity, UUID> {
    fun findByCoderIdAndReportDateGreaterThanEqualAndReportDateLessThanEqualOrderByReportDateAsc(
        coderId: UUID,
        from: LocalDate,
        to: LocalDate,
    ): List<CoderReportEntity>
}
