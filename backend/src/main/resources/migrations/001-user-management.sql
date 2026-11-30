-- Run once on an existing course database with the original t_user schema.
ALTER TABLE t_user
    ADD COLUMN display_name VARCHAR(12),
    ADD COLUMN phone VARCHAR(11),
    ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'student',
    ADD COLUMN status TINYINT NOT NULL DEFAULT 1,
    ADD COLUMN created_at DATETIME;
