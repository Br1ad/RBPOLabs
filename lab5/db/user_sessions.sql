-- psql -U postgres -d survey_db_lab4 -f db/user_sessions.sql
CREATE TABLE IF NOT EXISTS user_sessions (
    id                   uuid PRIMARY KEY,
    username             varchar(64)  NOT NULL,
    device_id            varchar(255),
    access_token         text         NOT NULL,
    refresh_token        text         NOT NULL UNIQUE,
    access_token_expiry  timestamptz  NOT NULL,
    refresh_token_expiry timestamptz  NOT NULL,
    status               varchar(16)  NOT NULL CHECK (status IN ('ACTIVE', 'USED', 'REVOKED'))
);

GRANT SELECT, INSERT, UPDATE ON user_sessions TO survey_app;
