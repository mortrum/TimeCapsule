-- V2__seed_app_users.sql

INSERT INTO app_user (id, email)
VALUES ('11111111-1111-1111-1111-111111111111', 'example@example.com')
ON CONFLICT (id) DO UPDATE
    SET email = EXCLUDED.email;

INSERT INTO app_user (id, email)
VALUES ('22222222-2222-2222-2222-222222222222', 'example2@example.com')
ON CONFLICT (id) DO UPDATE
    SET email = EXCLUDED.email;