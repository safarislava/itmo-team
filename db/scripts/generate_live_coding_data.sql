-- Demo data for manual testing of the live-coding interview.
-- Every person has the password "password".
--
-- | Email               | Role      | Room role   |
-- |---------------------|-----------|-------------|
-- | lead@demo.local     | TEAM_LEAD | INTERVIEWER |
-- | candidate@demo.local| CANDIDATE | CANDIDATE   |
-- | dev@demo.local      | DEVELOPER | not invited |
-- | hr@demo.local       | HR        | -           |
--
-- The interview starts a minute ago and lasts an hour, so the room is open right away.
-- Running the script again recreates the data with a new time slot.

DELETE FROM interview WHERE vacancy_id = '00000000-0000-0000-0000-00000000d001';
DELETE FROM vacancy WHERE vacancy_id = '00000000-0000-0000-0000-00000000d001';
UPDATE person SET team_id = NULL WHERE team_id = '00000000-0000-0000-0000-00000000b001';
DELETE FROM team WHERE team_id = '00000000-0000-0000-0000-00000000b001';
DELETE FROM person WHERE person_id IN (
    '00000000-0000-0000-0000-00000000a001',
    '00000000-0000-0000-0000-00000000a002',
    '00000000-0000-0000-0000-00000000a003',
    '00000000-0000-0000-0000-00000000a004'
);
DELETE FROM company WHERE company_id = '00000000-0000-0000-0000-00000000c001';

INSERT INTO company (company_id, name)
VALUES ('00000000-0000-0000-0000-00000000c001', 'Demo Company');

INSERT INTO person (person_id, name, email, password_hash, role, company_id)
VALUES
    ('00000000-0000-0000-0000-00000000a001', 'Иван Тимлидов', 'lead@demo.local',
     '$2a$10$pPLWWsz1.OT3HngxUQOo8e4ttdge/0AYJH9CeF6Jkpr3ywxD9vJJW', 'TEAM_LEAD', '00000000-0000-0000-0000-00000000c001'),
    ('00000000-0000-0000-0000-00000000a002', 'Анна Кандидатова', 'candidate@demo.local',
     '$2a$10$pPLWWsz1.OT3HngxUQOo8e4ttdge/0AYJH9CeF6Jkpr3ywxD9vJJW', 'CANDIDATE', NULL),
    ('00000000-0000-0000-0000-00000000a003', 'Пётр Разработчиков', 'dev@demo.local',
     '$2a$10$pPLWWsz1.OT3HngxUQOo8e4ttdge/0AYJH9CeF6Jkpr3ywxD9vJJW', 'DEVELOPER', '00000000-0000-0000-0000-00000000c001'),
    ('00000000-0000-0000-0000-00000000a004', 'Мария Эйчарова', 'hr@demo.local',
     '$2a$10$pPLWWsz1.OT3HngxUQOo8e4ttdge/0AYJH9CeF6Jkpr3ywxD9vJJW', 'HR', '00000000-0000-0000-0000-00000000c001');

INSERT INTO team (team_id, teamlead_id, name, company_id)
VALUES ('00000000-0000-0000-0000-00000000b001', '00000000-0000-0000-0000-00000000a001', 'Demo Team',
        '00000000-0000-0000-0000-00000000c001');

UPDATE person
SET team_id = '00000000-0000-0000-0000-00000000b001'
WHERE person_id IN ('00000000-0000-0000-0000-00000000a001', '00000000-0000-0000-0000-00000000a003');

INSERT INTO vacancy (vacancy_id, title, description, team_id, status, skill_ids)
VALUES ('00000000-0000-0000-0000-00000000d001', 'Kotlin Developer', 'Demo vacancy for the live-coding interview.',
        '00000000-0000-0000-0000-00000000b001', 'OPEN', '{}');

INSERT INTO resume (resume_id, s3key, filename, candidate_id)
VALUES ('00000000-0000-0000-0000-00000000e001', 'resumes/demo.pdf', 'demo.pdf', '00000000-0000-0000-0000-00000000a002');

INSERT INTO form (form_id, candidate_id)
VALUES ('00000000-0000-0000-0000-00000000f001', '00000000-0000-0000-0000-00000000a002');

INSERT INTO application (application_id, candidate_id, vacancy_id, resume_id, form_id, status)
VALUES ('00000000-0000-0000-0000-00000000f101', '00000000-0000-0000-0000-00000000a002',
        '00000000-0000-0000-0000-00000000d001', '00000000-0000-0000-0000-00000000e001',
        '00000000-0000-0000-0000-00000000f001', 'INTERVIEW');

INSERT INTO interview (candidate_id, teamlead_id, vacancy_id, scheduled_start, scheduled_end, status)
VALUES ('00000000-0000-0000-0000-00000000a002', '00000000-0000-0000-0000-00000000a001',
        '00000000-0000-0000-0000-00000000d001', NOW() - INTERVAL '1 minute', NOW() + INTERVAL '1 hour', 'SCHEDULED');

INSERT INTO language (language_id, name, version, source_filename, run_command)
VALUES ('00000000-0000-0000-0000-000000001a01', 'Kotlin', '2.4', 'Main.kt', 'kotlin Main.kt')
ON CONFLICT DO NOTHING;
