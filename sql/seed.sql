USE web_student_tracker;

-- Clear existing data
DELETE FROM clazz_course;
DELETE FROM student;
DELETE FROM course;
DELETE FROM clazz;
DELETE FROM teacher;

-- Reset auto increment
ALTER TABLE teacher AUTO_INCREMENT = 1;
ALTER TABLE course AUTO_INCREMENT = 1;
ALTER TABLE clazz AUTO_INCREMENT = 1;
ALTER TABLE student AUTO_INCREMENT = 1;

-- teachers
INSERT INTO teacher (fullname, email, password)
VALUES ('Zhang Wei', 'zhangwei@school.com', '123456'),
       ('Li Ming', 'liming@school.com', '123456'),
       ('Wang Fang', 'wangfang@school.com', '123456'),
       ('Chen Hong', 'chenhong@school.com', '123456');

-- courses (1 course : 1 teacher)
INSERT INTO course (name, teacher_id)
VALUES ('Java Programming', 1),
       ('Database Design', 2),
       ('Web Development', 3),
       ('Data Structure', 4);

-- clazzes
INSERT INTO clazz (name)
VALUES ('Class 2024-A'),
       ('Class 2024-B'),
       ('Class 2025-A');

-- clazz_course (m:n relationship)
INSERT INTO clazz_course (clazz_id, course_id)
VALUES (1, 1),  -- Class 2024-A takes Java Programming
       (1, 2),  -- Class 2024-A takes Database Design
       (1, 3),  -- Class 2024-A takes Web Development
       (2, 1),  -- Class 2024-B takes Java Programming
       (2, 4),  -- Class 2024-B takes Data Structure
       (3, 2),  -- Class 2025-A takes Database Design
       (3, 3);  -- Class 2025-A takes Web Development

-- students (n student : 1 clazz)
INSERT INTO student (fullname, email, password, clazz_id)
VALUES ('Liu Yang', 'liuyang@1043.com', '123456', 1),
       ('Chen Jing', 'chenjing@1043.com', '123456', 1),
       ('Huang Tao', 'huangtao@1043.com', '123456', 2),
       ('Zhao Min', 'zhaomin@1043.com', '123456', 2),
       ('Sun Lei', 'sunlei@1043.com', '123456', 3);
