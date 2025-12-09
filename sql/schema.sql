-- mysql -u root -p < schema.sql

-- Create the user 'webstudent'@'localhost'
-- Grant all privileges on all databases and tables to the user
-- Flush privileges to ensure the changes take effect immediately
# CREATE USER 'webstudent'@'localhost' IDENTIFIED BY 'webstudent';
# GRANT ALL PRIVILEGES ON *.* TO 'webstudent'@'localhost';
CREATE USER 'webstudent'@'%' IDENTIFIED BY 'webstudent';
GRANT ALL PRIVILEGES ON *.* TO 'webstudent'@'%';
FLUSH PRIVILEGES;

DROP DATABASE IF EXISTS web_student_tracker;
CREATE DATABASE IF NOT EXISTS web_student_tracker
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE web_student_tracker;

-- teacher
CREATE TABLE IF NOT EXISTS teacher
(
    id       INT NOT NULL AUTO_INCREMENT,
    fullname VARCHAR(90) DEFAULT NULL,
    email    VARCHAR(45) DEFAULT NULL,
    password VARCHAR(64) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY (email)
);

-- course (1 course : 1 teacher)
CREATE TABLE IF NOT EXISTS course
(
    id         INT NOT NULL AUTO_INCREMENT,
    name       VARCHAR(90) DEFAULT NULL,
    teacher_id INT         DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY (teacher_id),
    FOREIGN KEY (teacher_id) REFERENCES teacher (id)
);

-- clazz
CREATE TABLE IF NOT EXISTS clazz
(
    id   INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(90) DEFAULT NULL,
    PRIMARY KEY (id)
);

-- clazz_course (m clazz : n course)
CREATE TABLE IF NOT EXISTS clazz_course
(
    clazz_id  INT NOT NULL,
    course_id INT NOT NULL,
    PRIMARY KEY (clazz_id, course_id),
    FOREIGN KEY (clazz_id) REFERENCES clazz (id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
);

-- student (n student : 1 clazz)
CREATE TABLE IF NOT EXISTS student
(
    id       INT NOT NULL AUTO_INCREMENT,
    fullname VARCHAR(90) DEFAULT NULL,
    email    VARCHAR(45) DEFAULT NULL,
    password VARCHAR(64) DEFAULT NULL,
    clazz_id INT         DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY (email),
    FOREIGN KEY (clazz_id) REFERENCES clazz (id)
);
