-- Jalankan: psql -d daily_habit_tracker -f database/schema.sql

CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS habits (
    id          SERIAL PRIMARY KEY,
    user_id     INT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id INT          NOT NULL REFERENCES categories(id),
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    habit_type  VARCHAR(10)  NOT NULL CHECK (habit_type IN ('DAILY', 'WEEKLY')),
    target      INT          NOT NULL CHECK (target > 0),
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS habit_logs (
    id              SERIAL PRIMARY KEY,
    habit_id        INT         NOT NULL REFERENCES habits(id) ON DELETE CASCADE,
    completion_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (habit_id, completion_date)
);

INSERT INTO categories (name) VALUES
    ('Academic'), ('Health'), ('Personal'), ('Productivity')
ON CONFLICT (name) DO NOTHING;
