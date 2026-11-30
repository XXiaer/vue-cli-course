CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    display_name VARCHAR(12),
    phone VARCHAR(11),
    role VARCHAR(10) NOT NULL DEFAULT 'student',
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_name (name)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
