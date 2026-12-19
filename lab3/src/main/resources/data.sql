-- Тестовые данные (идемпотентно, не падает при повторном запуске)
INSERT INTO users (username, full_name, created_at)
VALUES ('ivan', 'Ivan Petrov', CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;

INSERT INTO users (username, full_name, created_at)
VALUES ('anna', 'Anna Smirnova', CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;

INSERT INTO surveys (title, author_id, starts_at, ends_at, status, created_at, updated_at)
SELECT 'Опрос по ИБ (черновик)', u.id, '2026-12-19T00:00:00Z', '2026-12-31T23:59:59Z', 'DRAFT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users u
WHERE u.username = 'ivan'
  AND NOT EXISTS (SELECT 1 FROM surveys WHERE title = 'Опрос по ИБ (черновик)');

INSERT INTO survey_questions (survey_id, text, required, allowed_options_json)
SELECT s.id, 'Используете ли вы 2FA?', TRUE, '["Да","Нет"]'
FROM surveys s
WHERE s.title = 'Опрос по ИБ (черновик)'
  AND NOT EXISTS (SELECT 1 FROM survey_questions WHERE survey_id = s.id AND text = 'Используете ли вы 2FA?');

INSERT INTO survey_questions (survey_id, text, required, allowed_options_json)
SELECT s.id, 'Как часто меняете пароли?', FALSE, '["Раз в месяц","Раз в год","Никогда"]'
FROM surveys s
WHERE s.title = 'Опрос по ИБ (черновик)'
  AND NOT EXISTS (SELECT 1 FROM survey_questions WHERE survey_id = s.id AND text = 'Как часто меняете пароли?');
