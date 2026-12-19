# Survey Builder (Лабораторная работа №3)

REST API сервиса **«Конструктор опросов»** (Java 21, Spring Boot 3, Spring Data JPA, локальный PostgreSQL без Docker).

## 1. Назначение и предметная модель

Приложение позволяет создавать опросы, добавлять вопросы, фиксировать участия респондентов и сохранять ответы.

**Сущности и связи:**
* `users` — пользователи (`username` уникален).
* `surveys` — опросы (`author_id -> users.id`, статус `DRAFT` / `ACTIVE` / `CLOSED`, интервал `starts_at` / `ends_at`).
* `survey_questions` — вопросы (`survey_id -> surveys.id`, флаг `required`, варианты ответов `allowed_options_json`).
* `survey_participations` — участия (`survey_id -> surveys.id`, `respondent_id -> users.id`, статус `IN_PROGRESS` / `SUBMITTED`, уникальная пара `(survey_id, respondent_id)`).
* `survey_answers` — ответы (`participation_id -> survey_participations.id`, `question_id -> survey_questions.id`, уникальная пара `(participation_id, question_id)`).

## 2. Реализованные бизнес-операции

1. `POST /api/surveys/{id}/publish` — публикация (`DRAFT -> ACTIVE`), если есть ≥ 1 вопрос и `endsAt > startsAt`.
2. `POST /api/surveys/{id}/close` — закрытие (`ACTIVE -> CLOSED`).
3. `POST /api/surveys/{id}/clone` — клонирование опроса и его вопросов в новый `DRAFT`.
4. `POST /api/survey-participations/{id}/submit` — отправка участия (`IN_PROGRESS -> SUBMITTED`), если опрос `ACTIVE` и даны ответы на все `required = true` вопросы.
5. `POST /api/survey-participations/{id}/reopen` — повторное открытие (`SUBMITTED -> IN_PROGRESS`, сброс `submittedAt`), пока опрос `ACTIVE`.

Дополнительно: `GET /api/survey-answers?userId={id}`.

## 3. Локальный запуск (без Docker)

1. Создай БД и ограниченного пользователя `survey_app` через `db/init.sql` (от имени `postgres`).
2. Задай переменные окружения (см. `.env.example`):
   * `DB_URL` (по умолчанию `jdbc:postgresql://localhost:5432/survey_db`)
   * `DB_USERNAME` (`survey_app`)
   * `DB_PASSWORD` (пароль пользователя `survey_app`)
3. Запусти приложение: `mvn spring-boot:run`.

При старте `src/main/resources/data.sql` автоматически добавляет тестовые записи.

## 4. Коллекция Postman

`postman/SurveyBuilderLab3.postman_collection.json` — папки `1. CRUD` и `2. Business Operations`.
