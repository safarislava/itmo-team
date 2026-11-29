--liquibase formatted sql
--changeset itmo-team:17-cleanup-expired-reservations-cron splitStatements:false

CREATE OR REPLACE PROCEDURE cleanup_expired_reservations()
AS $$
BEGIN
    DELETE FROM application_reservation
    WHERE expires_at < NOW();
END;
$$ LANGUAGE plpgsql;

DO $$
BEGIN
    PERFORM cron.schedule(
        'cleanup_expired_reservations',
        '*/10 * * * *',
        'CALL cleanup_expired_reservations();'
    );
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'pg_cron scheduling skipped: %', SQLERRM;
END $$;
