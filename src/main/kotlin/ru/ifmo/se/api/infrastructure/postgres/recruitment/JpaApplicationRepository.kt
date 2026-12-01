package ru.ifmo.se.api.infrastructure.postgres.recruitment

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface JpaApplicationRepository :
    JpaRepository<ApplicationEntity, UUID>,
    JpaSpecificationExecutor<ApplicationEntity> {
    fun findByCandidateIdAndVacancyId(
        candidateId: UUID,
        vacancyId: UUID,
    ): ApplicationEntity?

    fun findAllByResumeId(resumeId: UUID): List<ApplicationEntity>

    fun findAllByFormId(formId: UUID): List<ApplicationEntity>

    fun findAllByVacancyId(vacancyId: UUID): List<ApplicationEntity>

    fun findAllByVacancyTeamId(teamId: UUID): List<ApplicationEntity>

    fun findAllByVacancyTeamCompanyId(companyId: UUID): List<ApplicationEntity>

    @Query(
        value = """
            WITH contest_tasks AS (
                SELECT ct.contest_id, COUNT(DISTINCT ct.task_id)::INT AS total_tasks
                FROM contest_task ct
                GROUP BY ct.contest_id
            ),
            candidate_submissions AS (
                SELECT
                    s.contest_id,
                    COUNT(s.submission_id)::INT AS submissions_count,
                    COUNT(DISTINCT CASE WHEN sr.verdict = 'OK' THEN s.task_id END)::INT AS tasks_solved,
                    AVG(s.ai_score)::FLOAT AS avg_ai_score
                FROM submission s
                LEFT JOIN submission_response sr ON s.submission_id = sr.submission_id
                WHERE s.sender_id = :candidateId
                GROUP BY s.contest_id
            )
            SELECT
                c.contest_id AS contestId,
                c.name AS contestName,
                COALESCE(ct.total_tasks, 0)::INT AS totalTasks,
                COALESCE(cs.tasks_solved, 0)::INT AS tasksSolved,
                COALESCE(cs.submissions_count, 0)::INT AS submissionsCount,
                cs.avg_ai_score AS aiScoreAverage,
                (
                    COALESCE(cs.tasks_solved, 0) * 100.0 * (1.0 - COALESCE(cs.avg_ai_score, 0.0) / 100.0)
                )::FLOAT AS score
            FROM vacancy_contest vc
            JOIN contest c ON vc.contest_id = c.contest_id
            LEFT JOIN contest_tasks ct ON c.contest_id = ct.contest_id
            LEFT JOIN candidate_submissions cs ON c.contest_id = cs.contest_id
            WHERE vc.vacancy_id = :vacancyId
            ORDER BY c.scheduled_time ASC, c.contest_id ASC
        """,
        nativeQuery = true,
    )
    fun findContestResults(
        @Param("vacancyId") vacancyId: UUID,
        @Param("candidateId") candidateId: UUID,
    ): List<ApplicationContestResultProjection>
}
