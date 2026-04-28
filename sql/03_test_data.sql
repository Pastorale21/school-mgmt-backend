-- =============================================================
-- 测试数据(开发调试用,正式环境别跑)
-- 内容:
--   2 个院系,3 个专业
--   3 个教师 + 6 个学生(均带可登录账号)
--   5 门课程,4 个开课,带排课时间
--   几条选课记录
-- 所有测试账号统一密码:Test@123  (BCrypt 哈希)
-- =============================================================

USE school_mgmt;

-- ---------- 院系 ----------
INSERT INTO department (dept_id, dept_name) VALUES
    (1, '计算机学院'),
    (2, '数学学院');

-- ---------- 专业 ----------
INSERT INTO major (major_id, dept_id, major_name, total_credits) VALUES
    (1, 1, '计算机科学与技术', 160.0),
    (2, 1, '软件工程',         158.0),
    (3, 2, '数学与应用数学',   155.0);

-- ---------- 教师账号(user) ----------
-- BCrypt('Test@123') = $2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue
INSERT INTO `user` (user_id, username, password_hash, role, email, status) VALUES
    (10, 'T0001', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'teacher', 't0001@school.edu', 1),
    (11, 'T0002', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'teacher', 't0002@school.edu', 1),
    (12, 'T0003', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'teacher', 't0003@school.edu', 1);

-- ---------- 教师 ----------
INSERT INTO teacher (teacher_id, user_id, dept_id, name, title) VALUES
    ('T0001', 10, 1, '王老师', '教授'),
    ('T0002', 11, 1, '李老师', '副教授'),
    ('T0003', 12, 2, '赵老师', '讲师');

-- ---------- 学生账号(user) ----------
INSERT INTO `user` (user_id, username, password_hash, role, email, status) VALUES
    (100, '20240101', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'student', 's2024101@school.edu', 1),
    (101, '20240102', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'student', 's2024102@school.edu', 1),
    (102, '20240103', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'student', 's2024103@school.edu', 1),
    (103, '20240201', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'student', 's2024201@school.edu', 1),
    (104, '20240202', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'student', 's2024202@school.edu', 1),
    (105, '20240301', '$2b$10$MNh32X6am8FsPawXEL9pWujOxGQeIfPJIEQ/cd9ZM9FMEevwsbvue', 'student', 's2024301@school.edu', 1);

-- ---------- 学生 ----------
INSERT INTO student (student_id, user_id, major_id, name, gender, enroll_year, class_name) VALUES
    ('20240101', 100, 1, '张三', 'M', 2024, '计科2401'),
    ('20240102', 101, 1, '李四', 'F', 2024, '计科2401'),
    ('20240103', 102, 1, '王五', 'M', 2024, '计科2402'),
    ('20240201', 103, 2, '赵六', 'F', 2024, '软工2401'),
    ('20240202', 104, 2, '孙七', 'M', 2024, '软工2401'),
    ('20240301', 105, 3, '周八', 'F', 2024, '数学2401');

-- ---------- 课程 ----------
INSERT INTO course (course_id, dept_id, course_name, credits, hours, course_type, regular_weight, exam_weight) VALUES
    ('CS101', 1, '数据结构',       4.0, 64, 'required', 0.30, 0.70),
    ('CS102', 1, '操作系统',       3.5, 56, 'required', 0.30, 0.70),
    ('CS201', 1, '数据库系统',     3.0, 48, 'required', 0.40, 0.60),
    ('SE101', 1, '软件工程导论',   2.0, 32, 'elective', 0.50, 0.50),
    ('MA101', 2, '高等数学',       5.0, 80, 'general',  0.20, 0.80);

-- ---------- 开课(都开在当前学期 semester_id=1) ----------
-- 注意:semester_id 假设 02_init_data.sql 创建的学期 id=1,如果不是请改一下
INSERT INTO course_offering (offering_id, course_id, teacher_id, semester_id, class_section, capacity, current_count) VALUES
    (1, 'CS101', 'T0001', 1, 1, 60, 0),
    (2, 'CS102', 'T0002', 1, 1, 50, 0),
    (3, 'CS201', 'T0001', 1, 1, 50, 0),
    (4, 'MA101', 'T0003', 1, 1, 80, 0);

-- ---------- 排课 ----------
-- 数据结构:周一 1-2 节,1-16 周,教 1-301
-- 操作系统:周二 3-4 节,1-16 周,教 1-302
-- 数据库:  周三 5-6 节,1-16 周,教 1-303
-- 高数:    周一 3-4 节 + 周四 1-2 节,1-18 周
INSERT INTO course_schedule (offering_id, day_of_week, start_section, end_section, start_week, end_week, classroom) VALUES
    (1, 1, 1, 2, 1, 16, '教1-301'),
    (2, 2, 3, 4, 1, 16, '教1-302'),
    (3, 3, 5, 6, 1, 16, '教1-303'),
    (4, 1, 3, 4, 1, 18, '教2-101'),
    (4, 4, 1, 2, 1, 18, '教2-101');

-- ---------- 测试用选课记录 ----------
-- 张三(20240101)选了 数据结构 + 操作系统
-- 李四(20240102)选了 数据结构 + 数据库 + 高数
INSERT INTO enrollment (student_id, offering_id, status) VALUES
    ('20240101', 1, 'selected'),
    ('20240101', 2, 'selected'),
    ('20240102', 1, 'selected'),
    ('20240102', 3, 'selected'),
    ('20240102', 4, 'selected');

-- 同步 current_count
UPDATE course_offering SET current_count = 2 WHERE offering_id = 1;
UPDATE course_offering SET current_count = 1 WHERE offering_id IN (2, 3, 4);
