--liquibase formatted sql

--changeset denis.kaydunov:1
CREATE TABLE course_settings (
                                 id UUID PRIMARY KEY,
                                 start_date TIMESTAMP,
                                 end_date TIMESTAMP,
                                 is_public BOOLEAN DEFAULT FALSE
);

CREATE TABLE students (
                          id UUID PRIMARY KEY,
                          first_name VARCHAR(255),
                          last_name VARCHAR(255),
                          email VARCHAR(255) UNIQUE,
                          date_of_birth DATE,
                          coins DECIMAL(19, 2)
);

CREATE TABLE courses (
                         id UUID PRIMARY KEY,
                         title VARCHAR(255) NOT NULL,
                         description TEXT,
                         price DECIMAL(19, 2),
                         coins_paid DECIMAL(19, 2),
                         settings_id UUID UNIQUE,
                         CONSTRAINT fk_course_settings FOREIGN KEY (settings_id) REFERENCES course_settings(id)
);

CREATE TABLE lessons (
                         id UUID PRIMARY KEY,
                         title VARCHAR(255),
                         duration INT,
                         course_id UUID NOT NULL,
                         CONSTRAINT fk_lesson_course FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE student_courses (
                                 student_id UUID NOT NULL,
                                 course_id UUID NOT NULL,
                                 PRIMARY KEY (student_id, course_id),
                                 CONSTRAINT fk_sc_student FOREIGN KEY (student_id) REFERENCES students(id),
                                 CONSTRAINT fk_sc_course FOREIGN KEY (course_id) REFERENCES courses(id)
);