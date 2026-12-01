--liquibase formatted sql
--changeset itmo-team:19-seed-admin

INSERT INTO person (person_id, name, email, password_hash, role)
VALUES (gen_random_uuid(), 'Admin', 'admin@example.com', '$2a$10$Q/qAE7D/Hz3b7c/OhpYUl.KTduzwDs.iIxe7q3YZbjeavmlOMiKVW', 'ADMIN')
ON CONFLICT (email) DO NOTHING;
