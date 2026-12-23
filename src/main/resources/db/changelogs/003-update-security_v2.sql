DELETE FROM trainee_trainers;
DELETE FROM trainings;
DELETE FROM trainees;
DELETE FROM trainers;
DELETE FROM users;

ALTER TABLE users
    ADD COLUMN role VARCHAR(50) NOT NULL,
    ADD COLUMN failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN locked_until TIMESTAMP WITH TIME ZONE;
