package ru.ifmo.se.api.infrastructure.postgres.analytics

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDate
import java.util.UUID

interface JpaCoderReportRepository : JpaRepository<CoderReportEntity, UUID> {
    @Query(
        value = """
        WITH inserted AS (
            INSERT INTO coder_report (report_id, coder_id, count_opened_pr, count_closed_pr, count_reviewed_pr, count_commits, report_date)
            VALUES (:id, :coderId, :countOpenedPr, :countClosedPr, :countReviewedPr, :countCommits, :reportDate)
            ON CONFLICT (coder_id, report_date) DO UPDATE SET
                count_opened_pr = EXCLUDED.count_opened_pr,
                count_closed_pr = EXCLUDED.count_closed_pr,
                count_reviewed_pr = EXCLUDED.count_reviewed_pr,
                count_commits = EXCLUDED.count_commits
            RETURNING *
        )
        SELECT * FROM inserted
        """,
        nativeQuery = true,
    )
    fun upsert(
        id: UUID,
        coderId: UUID,
        countOpenedPr: Int,
        countClosedPr: Int,
        countReviewedPr: Int,
        countCommits: Int,
        reportDate: LocalDate,
    ): CoderReportEntity

    @Query(
        value = """
        SELECT p.person_id AS coderId, d.report_date::date AS reportDate
        FROM person p
        CROSS JOIN generate_series(CAST(:from AS date), CAST(:to AS date), interval '1 day') AS d(report_date)
        LEFT JOIN coder_report cr
               ON cr.coder_id = p.person_id
              AND cr.report_date = d.report_date::date
        WHERE p.role = 'DEVELOPER'
          AND cr.report_id IS NULL
        ORDER BY d.report_date, p.person_id
        """,
        nativeQuery = true,
    )
    fun findMissingReportDatesBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<MissingCoderReportDateProjection>

    fun findByCoderIdAndReportDateGreaterThanEqualAndReportDateLessThanEqualOrderByReportDateAsc(
        coderId: UUID,
        from: LocalDate,
        to: LocalDate,
    ): List<CoderReportEntity>
}
