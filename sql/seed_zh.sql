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
VALUES ('张伟', 'zhangwei@school.com', '123456'),
       ('李明', 'liming@school.com', '123456'),
       ('王芳', 'wangfang@school.com', '123456'),
       ('陈红', 'chenhong@school.com', '123456'),
       ('刘洋', 'liuyang@school.com', '123456');

-- courses (1 course : 1 teacher)
INSERT INTO course (name, teacher_id)
VALUES ('高等数学', 1),
       ('大学物理', 2),
       ('程序设计基础', 3),
       ('数据库原理', 4),
       ('计算机网络', 5);

-- clazzes
INSERT INTO clazz (name)
VALUES ('计算机科学2024级1班'),
       ('计算机科学2024级2班'),
       ('软件工程2024级1班'),
       ('信息安全2025级1班');

-- clazz_course (m:n relationship)
INSERT INTO clazz_course (clazz_id, course_id)
VALUES (1, 1),  -- 计科2024-1 选修 高等数学
       (1, 2),  -- 计科2024-1 选修 大学物理
       (1, 3),  -- 计科2024-1 选修 程序设计基础
       (1, 4),  -- 计科2024-1 选修 数据库原理
       (2, 1),  -- 计科2024-2 选修 高等数学
       (2, 3),  -- 计科2024-2 选修 程序设计基础
       (2, 5),  -- 计科2024-2 选修 计算机网络
       (3, 1),  -- 软工2024-1 选修 高等数学
       (3, 3),  -- 软工2024-1 选修 程序设计基础
       (3, 4),  -- 软工2024-1 选修 数据库原理
       (4, 3),  -- 信安2025-1 选修 程序设计基础
       (4, 5);  -- 信安2025-1 选修 计算机网络

-- students (n student : 1 clazz)
INSERT INTO student (fullname, email, password, clazz_id)
VALUES ('赵明远', 'zhaomingyuan@stu.edu.cn', '123456', 1),
       ('钱思雨', 'qiansiyu@stu.edu.cn', '123456', 1),
       ('孙浩然', 'sunhaoran@stu.edu.cn', '123456', 1),
       ('李雪婷', 'lixueting@stu.edu.cn', '123456', 2),
       ('周天宇', 'zhoutianyu@stu.edu.cn', '123456', 2),
       ('吴佳琪', 'wujiaqi@stu.edu.cn', '123456', 2),
       ('郑凯文', 'zhengkaiwen@stu.edu.cn', '123456', 3),
       ('王诗涵', 'wangshihan@stu.edu.cn', '123456', 3),
       ('冯子轩', 'fengzixuan@stu.edu.cn', '123456', 4),
       ('陈雨萱', 'chenyuxuan@stu.edu.cn', '123456', 4);
