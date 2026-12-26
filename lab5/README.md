# Survey Builder (Лабораторная работа №4 — Spring Security)

## Лабораторная работа №5

**Дата и время выполнения:** 26.12.2026 15:30 (МСК)  
**Исполнитель:** Мавлявиев Урал

REST API сервиса **«Конструктор опросов»** (Java 21, Spring Boot 3.4.2, Spring Data JPA, Spring Security, PostgreSQL).

## 1. Реализованные механизмы безопасности

* **HTTP Basic Auth** + **CSRF-защита** (`CookieCsrfTokenRepository.withHttpOnlyFalse()`, `CsrfTokenRequestAttributeHandler`) для всех запросов, изменяющих данные (`POST`, `PATCH`, `DELETE`).
* **Получение CSRF-токена:** `GET /api/auth/csrf` возвращает `{ headerName, parameterName, token }` и устанавливает cookie `XSRF-TOKEN`. Для изменяющих запросов передавайте заголовок `X-XSRF-TOKEN: <token>`.
* **Аутентификация из БД:** `DbUserDetailsService` загружает пользователей из таблицы `users`, учитывая флаги состояния `enabled` и `locked`.
* **Хранение паролей:** `BCryptPasswordEncoder` (`password_hash` не возвращается в DTO).
* **Регистрация:** `POST /auth/register` проверяет уникальность `username` (`409 Conflict`), надёжность пароля (от 8 символов, верхний и нижний регистр, цифра, спецсимвол — иначе `400 Bad Request`) и **жёстко назначает роль `RESPONDENT`** (нельзя получить `ADMIN` / `ORGANIZER` при регистрации).
* **Авторизация:** комбинация `SecurityFilterChain` и `@PreAuthorize` с контекстным контролем владения (`@accessGuard`):
  * `ADMIN` — полный доступ, включая `/api/users/**`.
  * `ORGANIZER` — создание и управление своими опросами и вопросами (`publish`, `close`, `clone`).
  * `RESPONDENT` — просмотр опросов, участие и работа со своими ответами (`submit`, `reopen`).
* **Обработка ошибок (`ApiErrorHandler` + `SecurityConfig`):**
  * `401 Unauthorized` — нет аутентификации или неверные/заблокированные учётные данные;
  * `403 Forbidden` — недостаточно прав или попытка доступа к чужому ресурсу / нет CSRF-токена;
  * `409 Conflict` — нарушение бизнес-правил (`publish`, `submit`, `reopen`, `close`) или уникальности БД;
  * `400 Bad Request` — ошибка валидации / слабый пароль.
  * Stacktrace и внутренние сообщения Spring не раскрываются.

## 2. Тестовые учётные записи (создаются автоматически в `DataInitializer`)

| Логин | Пароль | Роль | Состояние |
|---|---|---|---|
| `admin` | `Admin123!` | `ADMIN` | активен |
| `ivan` | `Ivan123!` | `ORGANIZER` | активен (автор опроса #1) |
| `anna` | `Anna123!` | `RESPONDENT` | активна |
| `blocked` | `Blocked123!` | `RESPONDENT` | `locked = true` |

## 3. Настройка БД и запуск

```powershell
docker compose up -d
$env:DB_PASSWORD="change_me_strong"
mvn spring-boot:run
```

## 4. Коллекция Postman

Файл `postman/SurveyBuilderLab5.postman_collection.json` содержит:
* `01. Auth & CSRF` — получение CSRF-токена (сохраняется в `{{csrfToken}}`), регистрация, слабый пароль (`400`), дубликат (`409`), вход под `blocked` (`401`);
* `02. Users (ADMIN)` — CRUD пользователей от `admin` и отказ для `anna` (`403`);
* `03. Surveys & Questions` — CRUD и бизнес-операции (`publish`, `clone`, `close`) с проверкой ролей (`403` для `anna`);
* `04. Participations & Answers` — создание участия, ответы, `submit`, `reopen` и негативные сценарии (`403` без CSRF, `409` после закрытия опроса).

## JWT и refresh-сессии

- `POST /auth/login` (200), `POST /auth/register` (201), `POST /auth/refresh` (200) возвращают `accessToken` и `refreshToken`.
- Подпись HS256, claims `sub`, `jti`, `iat`, `exp`, `type`. Ключ: имя «Урал», повторённое в UTF-8 до 32 байт (учебное требование; в реальной системе нужен случайный секрет).
- Access передаётся в `Authorization: Bearer`, CSRF-токен для таких запросов не нужен. HTTP Basic из лабы 4 сохранён.
- Сессии хранятся в таблице `user_sessions`: `ACTIVE` → `USED`; повтор использованного refresh переводит запись в `REVOKED`.
- Права на таблицу: `db/user_sessions.sql` (выполнить до первого запуска).

Проверка после шагов 3 и 4 папки `05. JWT и сессии`:

```sql
SELECT username, device_id, status, refresh_token_expiry FROM user_sessions ORDER BY refresh_token_expiry;
```

## Opaque-токены и сравнение производительности

`OpaqueTokenService` выдаёт случайные 32 байта, отдельное объектное хранилище в памяти (`OpaqueTokenStore`) держит их SHA-256 и данные. Тесты без БД: `mvn test`, отчёт: `target/token-performance.md`.
