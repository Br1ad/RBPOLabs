-- Выполнить от имени суперпользователя postgres (например, через psql -U postgres -f db/init.sql)
CREATE DATABASE survey_db;

CREATE USER survey_app WITH PASSWORD 'change_me_strong';
GRANT CONNECT ON DATABASE survey_db TO survey_app;

\c survey_db

-- Ограниченный пользователь для работы приложения (без прав SUPERUSER / CREATEDB / DROP DATABASE)
GRANT USAGE, CREATE ON SCHEMA public TO survey_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO survey_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO survey_app;
