--liquibase formatted sql

--changeset denis.kaydunov:2
-- Сначала заполняем настройки курсов (5 записей)
INSERT INTO course_settings (id, start_date, end_date, is_public)
VALUES (gen_random_uuid(), '2024-02-01 10:00:00', '2024-05-01 18:00:00', TRUE),
       (gen_random_uuid(), '2024-03-15 09:00:00', '2024-06-15 17:00:00', TRUE),
       (gen_random_uuid(), '2024-04-10 12:00:00', '2024-07-10 20:00:00', FALSE),
       (gen_random_uuid(), '2024-05-20 08:00:00', '2024-08-20 16:00:00', TRUE),
       (gen_random_uuid(), '2024-06-01 11:00:00', '2024-09-01 19:00:00', TRUE);

-- Заполняем студентов (5 записей)
INSERT INTO students (id, first_name, last_name, email, date_of_birth, coins)
VALUES (gen_random_uuid(), 'Ivan', 'Ivanov', 'ivan@example.com', '2000-05-15', 100.00),
       (gen_random_uuid(), 'Maria', 'Petrova', 'maria@example.com', '2001-09-20', 250.50),
       (gen_random_uuid(), 'Denis', 'Sidorov', 'denis@example.com', '1999-12-01', 50.00),
       (gen_random_uuid(), 'Anna', 'Kuznetsova', 'anna@example.com', '2002-03-10', 500.00),
       (gen_random_uuid(), 'Alex', 'Smirnov', 'alex@example.com', '2000-01-25', 10.00),
       (gen_random_uuid(), 'Petr', 'Petrov', 'petr@example.com', '1998-03-12', 150.00),
       (gen_random_uuid(), 'Elena', 'Sokolova', 'elena@example.com', '2003-07-22', 300.00),
       (gen_random_uuid(), 'Dmitry', 'Volkov', 'dima@example.com', '2000-11-05', 75.00),
       (gen_random_uuid(), 'Olga', 'Morozova', 'olga@example.com', '2002-12-30', 420.00),
       (gen_random_uuid(), 'Sergey', 'Pavlov', 'sergey@example.com', '2001-01-14', 20.00);


-- Заполняем курсы (5 записей), привязывая их к созданным настройкам
-- Используем подзапрос для получения ID из course_settings
INSERT INTO courses (id, title, description, price, coins_paid, settings_id)
SELECT gen_random_uuid(), 'Java Developer', 'Full course for beginners', 500.00, 50.00, id
FROM course_settings
LIMIT 1 OFFSET 0;
INSERT INTO courses (id, title, description, price, coins_paid, settings_id)
SELECT gen_random_uuid(), 'Python for Data Science', 'Intro to ML and AI', 450.00, 40.00, id
FROM course_settings
LIMIT 1 OFFSET 1;
INSERT INTO courses (id, title, description, price, coins_paid, settings_id)
SELECT gen_random_uuid(),
       'Spring Boot Microservices',
       'Advanced backend patterns',
       600.00,
       60.00,
       id
FROM course_settings
LIMIT 1 OFFSET 2;
INSERT INTO courses (id, title, description, price, coins_paid, settings_id)
SELECT gen_random_uuid(), 'React & Redux', 'Frontend mastery', 300.00, 30.00, id
FROM course_settings
LIMIT 1 OFFSET 3;
INSERT INTO courses (id, title, description, price, coins_paid, settings_id)
SELECT gen_random_uuid(), 'SQL Fundamentals', 'Learn databases from scratch', 200.00, 20.00, id
FROM course_settings
LIMIT 1 OFFSET 4;

-- Заполняем уроки (распределяем по курсам от 2 до 6 на каждый)
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Introduction to Java', 45, id
FROM courses
WHERE title = 'Java Developer';
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Syntax and Loops', 60, id
FROM courses
WHERE title = 'Java Developer';
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'OOP Basics', 90, id
FROM courses
WHERE title = 'Java Developer';

INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Python Setup', 30, id
FROM courses
WHERE title = 'Python for Data Science';
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Pandas Library', 120, id
FROM courses
WHERE title = 'Python for Data Science';

INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'REST API', 60, id
FROM courses
WHERE title = 'Spring Boot Microservices';
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Dockerization', 45, id
FROM courses
WHERE title = 'Spring Boot Microservices';
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Auth with Keycloak', 90, id
FROM courses
WHERE title = 'Spring Boot Microservices';
INSERT INTO lessons (id, title, duration, course_id)
SELECT gen_random_uuid(), 'Kafka Messaging', 100, id
FROM courses
WHERE title = 'Spring Boot Microservices';

-- Заполняем связи студентов и курсов (кто на что записан)
-- Записываем ровно 7 студентов на курс SQL Fundamentals
INSERT INTO student_courses (student_id, course_id)
SELECT s.id, c.id
FROM students s, courses c
WHERE c.title = 'SQL Fundamentals'
  -- Условие, чтобы не добавить тех, кто уже записан (избегаем Primary Key violation)
  AND NOT EXISTS (
    SELECT 1 FROM student_courses sc
    WHERE sc.student_id = s.id AND sc.course_id = c.id
)
LIMIT 7;

--liquibase formatted sql

--changeset denis.kaydunov:8
-- Записываем 2 студентов на Java Developer
INSERT INTO student_courses (student_id, course_id)
SELECT s.id, c.id FROM students s, courses c
WHERE c.title = 'Java Developer'
ORDER BY s.email LIMIT 2;

-- Записываем 3 студентов на Python for Data Science
INSERT INTO student_courses (student_id, course_id)
SELECT s.id, c.id FROM students s, courses c
WHERE c.title = 'Python for Data Science'
ORDER BY s.email LIMIT 3;

-- Записываем 2 студентов на Spring Boot Microservices
INSERT INTO student_courses (student_id, course_id)
SELECT s.id, c.id FROM students s, courses c
WHERE c.title = 'Spring Boot Microservices'
ORDER BY s.last_name LIMIT 2 OFFSET 4;

-- Записываем 2 студентов на React & Redux
INSERT INTO student_courses (student_id, course_id)
SELECT s.id, c.id FROM students s, courses c
WHERE c.title = 'React & Redux'
ORDER BY s.first_name LIMIT 2 OFFSET 2;