--liquibase formatted sql
--changeset itmo-team:22-live-coding splitStatements:false

ALTER TABLE interview
    ADD COLUMN extended_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN language_id UUID,
    ADD COLUMN started_at TIMESTAMPTZ,
    ADD COLUMN ended_at TIMESTAMPTZ,
    ADD COLUMN recording_status VARCHAR(20) NOT NULL DEFAULT 'NONE',
    ADD COLUMN egress_id VARCHAR(100),
    ADD COLUMN final_code TEXT,
    ADD CONSTRAINT fk_interview_language
        FOREIGN KEY (language_id) REFERENCES language(language_id) ON DELETE SET NULL,
    ADD CONSTRAINT chk_interview_extended_minutes CHECK (extended_minutes >= 0),
    ADD CONSTRAINT chk_interview_recording_status
        CHECK (recording_status IN ('NONE', 'STARTING', 'RECORDING', 'PROCESSING', 'AVAILABLE', 'FAILED', 'EXPIRED')),
    ADD CONSTRAINT chk_interview_recording_video CHECK (recording_status <> 'AVAILABLE' OR video_s3key IS NOT NULL),
    ADD CONSTRAINT chk_interview_final_code_length CHECK (char_length(final_code) <= 131072),
    ADD CONSTRAINT uq_interview_egress UNIQUE (egress_id);

UPDATE interview
SET ended_at = LEAST(scheduled_end, NOW()),
    final_code = ''
WHERE status <> 'SCHEDULED';

UPDATE interview
SET recording_status = 'AVAILABLE'
WHERE video_s3key IS NOT NULL;

CREATE TABLE interview_participant (
    interview_id UUID NOT NULL REFERENCES interview(interview_id) ON DELETE CASCADE,
    person_id UUID NOT NULL REFERENCES person(person_id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL CHECK (role IN ('CANDIDATE', 'INTERVIEWER', 'MEMBER')),
    first_joined_at TIMESTAMPTZ,
    last_left_at TIMESTAMPTZ,
    reminded_at TIMESTAMPTZ,
    CONSTRAINT pk_interview_participant PRIMARY KEY (interview_id, person_id)
);

CREATE UNIQUE INDEX uq_interview_participant_role
    ON interview_participant (interview_id, role)
    WHERE role IN ('CANDIDATE', 'INTERVIEWER');

CREATE INDEX idx_interview_participant_person_id
    ON interview_participant (person_id);

CREATE TABLE interview_code_update (
    interview_id UUID NOT NULL REFERENCES interview(interview_id) ON DELETE CASCADE,
    revision INTEGER NOT NULL CHECK (revision > 0),
    op_id UUID NOT NULL,
    author_id UUID REFERENCES person(person_id) ON DELETE SET NULL,
    operation JSONB NOT NULL CHECK (jsonb_typeof(operation) = 'array'),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_interview_code_update PRIMARY KEY (interview_id, revision),
    CONSTRAINT uq_interview_code_update_op UNIQUE (interview_id, op_id)
);

CREATE INDEX idx_interview_open_room_end
    ON interview (scheduled_end)
    WHERE ended_at IS NULL;

CREATE INDEX idx_interview_unfinished_room
    ON interview (ended_at)
    WHERE ended_at IS NOT NULL AND final_code IS NULL AND recording_status <> 'EXPIRED';

CREATE INDEX idx_interview_expiration
    ON interview (ended_at)
    WHERE recording_status <> 'EXPIRED';

CREATE INDEX idx_interview_teamlead_schedule
    ON interview (teamlead_id, scheduled_start)
    WHERE status = 'SCHEDULED';

CREATE OR REPLACE FUNCTION
    add_interview_participants()
RETURNS TRIGGER
AS $$
BEGIN
    INSERT INTO interview_participant (interview_id, person_id, role)
    VALUES (NEW.interview_id, NEW.candidate_id, 'CANDIDATE'),
           (NEW.interview_id, NEW.teamlead_id, 'INTERVIEWER');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_add_interview_participants
    AFTER INSERT ON interview
    FOR EACH ROW
EXECUTE FUNCTION add_interview_participants();

CREATE OR REPLACE FUNCTION
    check_interview_participant()
RETURNS TRIGGER
AS $$
DECLARE
    v_candidate_id UUID;
    v_teamlead_id UUID;
    v_company_id UUID;
    v_person_role VARCHAR(20);
    v_person_company_id UUID;
BEGIN
    SELECT i.candidate_id, i.teamlead_id, t.company_id
    INTO v_candidate_id, v_teamlead_id, v_company_id
    FROM interview i
             JOIN vacancy v ON v.vacancy_id = i.vacancy_id
             JOIN team t ON t.team_id = v.team_id
    WHERE i.interview_id = NEW.interview_id;

    IF NEW.role = 'CANDIDATE' AND NEW.person_id <> v_candidate_id THEN
        RAISE EXCEPTION 'Персона % не кандидат собеседования %', NEW.person_id, NEW.interview_id;
    END IF;

    IF NEW.role = 'INTERVIEWER' AND NEW.person_id <> v_teamlead_id THEN
        RAISE EXCEPTION 'Персона % не тимлид собеседования %', NEW.person_id, NEW.interview_id;
    END IF;

    IF NEW.role = 'MEMBER' THEN
        SELECT p.role, p.company_id
        INTO v_person_role, v_person_company_id
        FROM person p
        WHERE p.person_id = NEW.person_id;

        IF v_person_role NOT IN ('TEAM_LEAD', 'DEVELOPER', 'MANAGER', 'HR')
            OR v_person_company_id IS DISTINCT FROM v_company_id THEN
            RAISE EXCEPTION 'На собеседование можно пригласить только сотрудника компании вакансии: %', NEW.person_id;
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_check_interview_participant
    BEFORE INSERT OR UPDATE OF person_id, role ON interview_participant
    FOR EACH ROW
EXECUTE FUNCTION check_interview_participant();

INSERT INTO interview_participant (interview_id, person_id, role)
SELECT i.interview_id, i.candidate_id, 'CANDIDATE'
FROM interview i
UNION ALL
SELECT i.interview_id, i.teamlead_id, 'INTERVIEWER'
FROM interview i
ON CONFLICT DO NOTHING;

CREATE OR REPLACE FUNCTION
    check_interview_code_update()
RETURNS TRIGGER
AS $$
DECLARE
    v_ended_at TIMESTAMPTZ;
    v_last_revision INTEGER;
BEGIN
    SELECT i.ended_at INTO v_ended_at
    FROM interview i
    WHERE i.interview_id = NEW.interview_id;

    IF v_ended_at IS NOT NULL THEN
        RAISE EXCEPTION 'Редактор собеседования % закрыт в %', NEW.interview_id, v_ended_at;
    END IF;

    SELECT MAX(c.revision) INTO v_last_revision
    FROM interview_code_update c
    WHERE c.interview_id = NEW.interview_id;

    IF NEW.revision <> COALESCE(v_last_revision, 0) + 1 THEN
        RAISE EXCEPTION 'Ревизия % кода собеседования % не следует за %', NEW.revision, NEW.interview_id, COALESCE(v_last_revision, 0);
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_check_interview_code_update
    BEFORE INSERT ON interview_code_update
    FOR EACH ROW
EXECUTE FUNCTION check_interview_code_update();

CREATE OR REPLACE FUNCTION
    extend_interview(
    p_interview_id UUID,
    p_person_id UUID,
    p_minutes INTEGER,
    p_min_minutes INTEGER,
    p_max_total_minutes INTEGER
)
RETURNS TIMESTAMPTZ
AS $$
DECLARE
    v_interview interview%ROWTYPE;
    v_new_end TIMESTAMPTZ;
    v_conflict_start TIMESTAMPTZ;
    v_conflict_end TIMESTAMPTZ;
BEGIN
    SELECT * INTO v_interview
    FROM interview
    WHERE interview_id = p_interview_id
    FOR UPDATE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Собеседование % не найдено', p_interview_id
            USING ERRCODE = 'no_data_found';
    END IF;

    IF v_interview.teamlead_id <> p_person_id THEN
        RAISE EXCEPTION 'Продлить собеседование может только проводящий его тимлид'
            USING ERRCODE = 'insufficient_privilege';
    END IF;

    IF v_interview.status <> 'SCHEDULED' OR v_interview.ended_at IS NOT NULL THEN
        RAISE EXCEPTION 'Собеседование не запланировано или уже закончилось'
            USING ERRCODE = 'object_not_in_prerequisite_state';
    END IF;

    IF NOW() < v_interview.scheduled_start OR NOW() >= v_interview.scheduled_end THEN
        RAISE EXCEPTION 'Продлить можно только идущее собеседование: % - %',
            v_interview.scheduled_start, v_interview.scheduled_end
            USING ERRCODE = 'object_not_in_prerequisite_state';
    END IF;

    IF p_minutes < p_min_minutes THEN
        RAISE EXCEPTION 'Собеседование продлевается минимум на % мин.', p_min_minutes
            USING ERRCODE = 'invalid_parameter_value';
    END IF;

    IF v_interview.extended_minutes + p_minutes > p_max_total_minutes THEN
        RAISE EXCEPTION 'Превышен лимит продления собеседования, осталось % мин.',
            GREATEST(p_max_total_minutes - v_interview.extended_minutes, 0)
            USING ERRCODE = 'object_not_in_prerequisite_state';
    END IF;

    v_new_end := v_interview.scheduled_end + make_interval(mins => p_minutes);

    SELECT i.scheduled_start, i.scheduled_end
    INTO v_conflict_start, v_conflict_end
    FROM interview i
    WHERE i.interview_id <> p_interview_id
      AND i.status = 'SCHEDULED'
      AND (i.teamlead_id IN (v_interview.teamlead_id, v_interview.candidate_id)
        OR i.candidate_id IN (v_interview.teamlead_id, v_interview.candidate_id))
      AND i.scheduled_start < v_new_end
      AND i.scheduled_end > v_interview.scheduled_end
    ORDER BY i.scheduled_start
    LIMIT 1;
    IF FOUND THEN
        RAISE EXCEPTION 'Продление пересекается с собеседованием в интервал % - %', v_conflict_start, v_conflict_end
            USING ERRCODE = 'object_not_in_prerequisite_state';
    END IF;

    UPDATE interview
    SET scheduled_end = v_new_end,
        extended_minutes = extended_minutes + p_minutes
    WHERE interview_id = p_interview_id;

    RETURN v_new_end;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION
    mark_missing_participants(p_grace INTERVAL)
RETURNS TABLE (missing_interview_id UUID, missing_person_id UUID)
AS $$
BEGIN
    RETURN QUERY
    UPDATE interview_participant ip
    SET reminded_at = NOW()
    FROM interview i
    WHERE i.interview_id = ip.interview_id
      AND i.status = 'SCHEDULED'
      AND i.ended_at IS NULL
      AND NOW() >= i.scheduled_start + p_grace
      AND NOW() < i.scheduled_end
      AND ip.first_joined_at IS NULL
      AND ip.reminded_at IS NULL
    RETURNING ip.interview_id, ip.person_id;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION
    expire_interview_recordings(p_retention INTERVAL)
RETURNS TABLE (expired_interview_id UUID, expired_video_s3key VARCHAR)
AS $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN
        SELECT i.interview_id, i.video_s3key
        FROM interview i
        WHERE i.ended_at < NOW() - p_retention
          AND i.recording_status <> 'EXPIRED'
        FOR UPDATE
    LOOP
        DELETE FROM interview_code_update c
        WHERE c.interview_id = r.interview_id;

        UPDATE interview i
        SET video_s3key = NULL,
            final_code = NULL,
            recording_status = 'EXPIRED'
        WHERE i.interview_id = r.interview_id;

        expired_interview_id := r.interview_id;
        expired_video_s3key := r.video_s3key;
        RETURN NEXT;
    END LOOP;
END;
$$ LANGUAGE plpgsql;
