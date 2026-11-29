--liquibase formatted sql
--changeset itmo-team:18-coder-report-unique

ALTER TABLE coder_report
    ALTER COLUMN coder_id SET NOT NULL,
    ADD CONSTRAINT uq_coder_report_coder_date UNIQUE (coder_id, report_date);
