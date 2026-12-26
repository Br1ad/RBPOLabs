# Survey Builder (Лабораторная работа №4)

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

## 4. Безопасность

HTTP Basic + CSRF (`GET /api/csrf`, заголовок `X-CSRF-TOKEN`, cookie `JSESSIONID`). Регистрация: `POST /api/auth/register`.
Перед запуском задайте `ADMIN_PASSWORD` (создаётся пользователь `admin`) и `DEMO_PASSWORD` (пароль для `ivan` и `anna`).

Состояния учётной записи: отключена администратором (`enabled`), временно заблокирована после 5 неверных паролей (`locked_until`).

| Операция | Кто может |
|---|---|
| Управление пользователями | ADMIN; свой профиль — сам пользователь |
| Изменение, публикация, закрытие, клонирование опроса и его вопросов | автор или ADMIN |
| Просмотр черновика | автор или ADMIN |
| Ответы: создание и изменение | только участник, до отправки |
| Отправка участия | участник или ADMIN |
| Переоткрытие участия | автор опроса или ADMIN |

## 5. Коллекция Postman

`postman/SurveyBuilderLab4.postman_collection.json`. Заполните переменные `adminPassword` и `demoPassword`, запускайте папки по порядку.

Папка `5. CRUD всех сущностей` использует токен и идентификаторы из папок 1 и 2, поэтому сначала запустите их.

## 6. Все эндпоинты

| Метод | Путь |
|---|---|
| PATCH | `/api/admin/users/{id}` |
| GET | `/api/auth/me` |
| POST | `/api/auth/register` |
| GET | `/api/csrf` |
| GET | `/api/survey-answers` |
| POST | `/api/survey-answers` |
| DELETE | `/api/survey-answers/{id}` |
| GET | `/api/survey-answers/{id}` |
| PATCH | `/api/survey-answers/{id}` |
| GET | `/api/survey-participations` |
| POST | `/api/survey-participations` |
| DELETE | `/api/survey-participations/{id}` |
| GET | `/api/survey-participations/{id}` |
| PATCH | `/api/survey-participations/{id}` |
| POST | `/api/survey-participations/{id}/reopen` |
| POST | `/api/survey-participations/{id}/submit` |
| GET | `/api/survey-questions` |
| POST | `/api/survey-questions` |
| DELETE | `/api/survey-questions/{id}` |
| GET | `/api/survey-questions/{id}` |
| PATCH | `/api/survey-questions/{id}` |
| GET | `/api/surveys` |
| POST | `/api/surveys` |
| DELETE | `/api/surveys/{id}` |
| GET | `/api/surveys/{id}` |
| PATCH | `/api/surveys/{id}` |
| POST | `/api/surveys/{id}/clone` |
| POST | `/api/surveys/{id}/close` |
| POST | `/api/surveys/{id}/publish` |
| GET | `/api/users` |
| POST | `/api/users` |
| DELETE | `/api/users/{id}` |
| GET | `/api/users/{id}` |
| PATCH | `/api/users/{id}` |
