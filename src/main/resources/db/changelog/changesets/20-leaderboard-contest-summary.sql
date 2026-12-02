--liquibase formatted sql
--changeset itmo-team:20-leaderboard-contest-summary splitStatements:false

CREATE OR REPLACE FUNCTION
    get_candidate_leaderboard(
        p_vacancy_id UUID,
        p_motivation_weight FLOAT,
        p_soft_skills_weight FLOAT,
        p_pet_projects_weight FLOAT,
        p_job_exp_weight FLOAT,
        p_hard_skills_weight FLOAT,
        p_work_format_weight FLOAT,
        p_contest_weight FLOAT DEFAULT 1.0,
        p_ai_weight FLOAT DEFAULT 1.0
    )
RETURNS TABLE (
    application_id UUID,
    candidate_id UUID,
    name VARCHAR,
    vacancy_id UUID,
    resume_id UUID,
    form_id UUID,
    status VARCHAR(20),
    motivation SMALLINT,
    soft_skills SMALLINT,
    pet_projects SMALLINT,
    job_exp SMALLINT,
    hard_skills SMALLINT,
    work_format SMALLINT,
    score FLOAT
) AS $$
BEGIN
    RETURN QUERY
    WITH contest_stats AS (
        SELECT
            s.sender_id AS candidate_id,
            COUNT(s.submission_id)::INT AS submissions_count,
            COUNT(DISTINCT CASE WHEN sr.verdict = 'OK' THEN s.task_id END)::INT AS tasks_solved,
            AVG(s.ai_score)::FLOAT AS avg_ai_score
        FROM submission s
        JOIN vacancy_contest vc ON s.contest_id = vc.contest_id AND vc.vacancy_id = p_vacancy_id
        LEFT JOIN submission_response sr ON s.submission_id = sr.submission_id
        GROUP BY s.sender_id
    )
    SELECT
        a.application_id,
        a.candidate_id,
        p.name,
        a.vacancy_id,
        a.resume_id,
        a.form_id,
        a.status,
        sc.motivation,
        sc.soft_skills,
        sc.pet_projects,
        sc.job_exp,
        sc.hard_skills,
        sc.work_format,
        (
            COALESCE(
                sc.motivation * p_motivation_weight +
                sc.soft_skills * p_soft_skills_weight +
                sc.pet_projects * p_pet_projects_weight +
                sc.job_exp * p_job_exp_weight +
                sc.hard_skills * p_hard_skills_weight +
                sc.work_format * p_work_format_weight,
                0.0
            ) + (
                COALESCE(cs.tasks_solved, 0) * 100.0 * (1.0 - (COALESCE(cs.avg_ai_score, 0.0) / 100.0) * p_ai_weight)
            ) * p_contest_weight
        )::FLOAT AS score
    FROM application a
    JOIN person p ON a.candidate_id = p.person_id
    LEFT JOIN application_score sc ON a.application_id = sc.application_id
    LEFT JOIN contest_stats cs ON a.candidate_id = cs.candidate_id
    WHERE a.vacancy_id = p_vacancy_id
    ORDER BY score DESC, a.application_id ASC;
END;
$$ LANGUAGE plpgsql;
