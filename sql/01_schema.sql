-- =============================================================
-- 学生管理系统  数据库结构 v1.0
-- 适用 MySQL 8.0+
-- 字符集 utf8mb4,引擎 InnoDB
-- 严格按 ER 图设计,字段不擅自增减
-- =============================================================

USE school_mgmt;

-- 关闭外键检查,方便重建(执行完会重新打开)
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS grade;
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS course_schedule;
DROP TABLE IF EXISTS course_offering;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS semester;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS gpa_rule;
DROP TABLE IF EXISTS `user`;

-- =============================================================
-- 1. user  用户(身份与登录)
-- =============================================================
CREATE TABLE `user` (
    user_id        INT             NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username       VARCHAR(32)     NOT NULL                COMMENT '用户名',
    password_hash  VARCHAR(128)    NOT NULL                COMMENT '密码哈希(BCrypt)',
    role           ENUM('admin','teacher','student') NOT NULL COMMENT '角色',
    email          VARCHAR(64)     DEFAULT NULL            COMMENT '邮箱',
    phone          VARCHAR(20)     DEFAULT NULL            COMMENT '手机号',
    status         TINYINT         NOT NULL DEFAULT 1      COMMENT '1=启用 0=停用',
    last_login_at  DATETIME        DEFAULT NULL            COMMENT '上次登录时间',
    created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username),
    KEY idx_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================================
-- 2. department  院系
-- =============================================================
CREATE TABLE department (
    dept_id    INT          NOT NULL AUTO_INCREMENT COMMENT '院系ID',
    dept_name  VARCHAR(64)  NOT NULL                COMMENT '院系名称',
    PRIMARY KEY (dept_id),
    UNIQUE KEY uk_dept_name (dept_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='院系表';

-- =============================================================
-- 3. major  专业
-- =============================================================
CREATE TABLE major (
    major_id       INT           NOT NULL AUTO_INCREMENT COMMENT '专业ID',
    dept_id        INT           NOT NULL                COMMENT '所属院系',
    major_name     VARCHAR(64)   NOT NULL                COMMENT '专业名称',
    total_credits  DECIMAL(5,1)  NOT NULL DEFAULT 0.0    COMMENT '毕业总学分要求',
    PRIMARY KEY (major_id),
    UNIQUE KEY uk_dept_major (dept_id, major_name),
    KEY idx_dept (dept_id),
    CONSTRAINT fk_major_dept FOREIGN KEY (dept_id) REFERENCES department (dept_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专业表';

-- =============================================================
-- 4. teacher  教师
-- =============================================================
CREATE TABLE teacher (
    teacher_id  VARCHAR(20)  NOT NULL                COMMENT '工号',
    user_id     INT          NOT NULL                COMMENT '关联 user.user_id',
    dept_id     INT          NOT NULL                COMMENT '所属院系',
    name        VARCHAR(32)  NOT NULL                COMMENT '姓名',
    title       VARCHAR(32)  DEFAULT NULL            COMMENT '职称',
    PRIMARY KEY (teacher_id),
    UNIQUE KEY uk_user (user_id),
    KEY idx_dept (dept_id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES `user` (user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_teacher_dept FOREIGN KEY (dept_id) REFERENCES department (dept_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师表';

-- =============================================================
-- 5. student  学生
-- =============================================================
CREATE TABLE student (
    student_id     VARCHAR(20)   NOT NULL                COMMENT '学号',
    user_id        INT           NOT NULL                COMMENT '关联 user.user_id',
    major_id       INT           NOT NULL                COMMENT '所属专业',
    name           VARCHAR(32)   NOT NULL                COMMENT '姓名',
    gender         CHAR(1)       DEFAULT NULL            COMMENT 'M/F',
    enroll_year    SMALLINT      NOT NULL                COMMENT '入学年份',
    class_name     VARCHAR(32)   DEFAULT NULL            COMMENT '班级',
    total_credits  DECIMAL(5,1)  NOT NULL DEFAULT 0.0    COMMENT '已获学分(冗余,审核成绩时更新)',
    gpa            DECIMAL(3,2)  NOT NULL DEFAULT 0.00   COMMENT '当前GPA(冗余,审核成绩时更新)',
    PRIMARY KEY (student_id),
    UNIQUE KEY uk_user (user_id),
    KEY idx_major (major_id),
    KEY idx_enroll_year (enroll_year),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES `user` (user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major (major_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- =============================================================
-- 6. course  课程
-- =============================================================
CREATE TABLE course (
    course_id        VARCHAR(20)   NOT NULL                COMMENT '课程编号',
    dept_id          INT           NOT NULL                COMMENT '开课院系',
    course_name      VARCHAR(64)   NOT NULL                COMMENT '课程名',
    credits          DECIMAL(3,1)  NOT NULL                COMMENT '学分',
    hours            SMALLINT      NOT NULL                COMMENT '总学时',
    course_type      ENUM('required','elective','general','practical') NOT NULL
                                                          COMMENT '必修/选修/通识/实践',
    regular_weight   DECIMAL(3,2)  NOT NULL DEFAULT 0.30   COMMENT '平时分权重',
    exam_weight      DECIMAL(3,2)  NOT NULL DEFAULT 0.70   COMMENT '考试分权重',
    PRIMARY KEY (course_id),
    KEY idx_dept (dept_id),
    KEY idx_type (course_type),
    CONSTRAINT fk_course_dept FOREIGN KEY (dept_id) REFERENCES department (dept_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_weight CHECK (regular_weight + exam_weight = 1.00),
    CONSTRAINT chk_credits CHECK (credits > 0),
    CONSTRAINT chk_hours CHECK (hours > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- =============================================================
-- 7. semester  学期
-- =============================================================
CREATE TABLE semester (
    semester_id    INT          NOT NULL AUTO_INCREMENT COMMENT '学期ID',
    semester_name  VARCHAR(32)  NOT NULL                COMMENT '学期名,如 2025-2026-1',
    start_date     DATE         NOT NULL                COMMENT '开始日期',
    end_date       DATE         NOT NULL                COMMENT '结束日期',
    phase          ENUM('not_started','enrolling','teaching','grading','finished') NOT NULL
                                                       COMMENT '当前阶段',
    is_current     TINYINT      NOT NULL DEFAULT 0      COMMENT '是否当前学期(全表只能一行=1)',
    PRIMARY KEY (semester_id),
    UNIQUE KEY uk_semester_name (semester_name),
    KEY idx_is_current (is_current),
    CONSTRAINT chk_date CHECK (end_date > start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学期表';

-- =============================================================
-- 8. course_offering  开课
-- =============================================================
CREATE TABLE course_offering (
    offering_id    INT          NOT NULL AUTO_INCREMENT COMMENT '开课ID',
    course_id      VARCHAR(20)  NOT NULL                COMMENT '课程',
    teacher_id     VARCHAR(20)  NOT NULL                COMMENT '任课教师',
    semester_id    INT          NOT NULL                COMMENT '学期',
    class_section  TINYINT      NOT NULL DEFAULT 1      COMMENT '班次(同一课程多班次时区分)',
    capacity       INT          NOT NULL                COMMENT '容量上限',
    current_count  INT          NOT NULL DEFAULT 0      COMMENT '当前选课人数(冗余,选/退课时维护)',
    PRIMARY KEY (offering_id),
    UNIQUE KEY uk_course_semester_section (course_id, semester_id, class_section),
    KEY idx_teacher (teacher_id),
    KEY idx_semester (semester_id),
    CONSTRAINT fk_offering_course FOREIGN KEY (course_id) REFERENCES course (course_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_offering_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (teacher_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_offering_semester FOREIGN KEY (semester_id) REFERENCES semester (semester_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_capacity CHECK (capacity > 0),
    CONSTRAINT chk_count CHECK (current_count >= 0 AND current_count <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='开课表';

-- =============================================================
-- 9. course_schedule  上课时间
-- =============================================================
CREATE TABLE course_schedule (
    schedule_id     INT          NOT NULL AUTO_INCREMENT COMMENT '排课ID',
    offering_id     INT          NOT NULL                COMMENT '关联开课',
    day_of_week     TINYINT      NOT NULL                COMMENT '1-7=周一到周日',
    start_section   TINYINT      NOT NULL                COMMENT '起始节(第几节课)',
    end_section     TINYINT      NOT NULL                COMMENT '结束节',
    start_week      TINYINT      NOT NULL                COMMENT '起始周',
    end_week        TINYINT      NOT NULL                COMMENT '结束周',
    classroom       VARCHAR(32)  DEFAULT NULL            COMMENT '教室',
    PRIMARY KEY (schedule_id),
    KEY idx_offering (offering_id),
    KEY idx_dow_section (day_of_week, start_section),
    KEY idx_classroom_week (classroom, start_week, end_week),
    CONSTRAINT fk_schedule_offering FOREIGN KEY (offering_id) REFERENCES course_offering (offering_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT chk_dow CHECK (day_of_week BETWEEN 1 AND 7),
    CONSTRAINT chk_section CHECK (start_section BETWEEN 1 AND 14 AND end_section >= start_section),
    CONSTRAINT chk_week CHECK (start_week BETWEEN 1 AND 30 AND end_week >= start_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='排课/上课时间表';

-- =============================================================
-- 10. enrollment  选课
-- =============================================================
CREATE TABLE enrollment (
    enrollment_id  INT          NOT NULL AUTO_INCREMENT COMMENT '选课ID',
    student_id     VARCHAR(20)  NOT NULL                COMMENT '学生',
    offering_id    INT          NOT NULL                COMMENT '开课',
    enroll_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    is_retake      TINYINT      NOT NULL DEFAULT 0      COMMENT '是否重修',
    status         ENUM('selected','dropped','completed') NOT NULL DEFAULT 'selected'
                                                       COMMENT '选课状态',
    PRIMARY KEY (enrollment_id),
    UNIQUE KEY uk_student_offering (student_id, offering_id),
    KEY idx_student_status (student_id, status),
    KEY idx_offering (offering_id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES student (student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_enroll_offering FOREIGN KEY (offering_id) REFERENCES course_offering (offering_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='选课表';

-- =============================================================
-- 11. grade  成绩
-- =============================================================
CREATE TABLE grade (
    grade_id        INT           NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    enrollment_id   INT           NOT NULL                COMMENT '关联选课',
    regular_score   DECIMAL(5,2)  DEFAULT NULL            COMMENT '平时分',
    exam_score      DECIMAL(5,2)  DEFAULT NULL            COMMENT '考试分',
    total_score     DECIMAL(5,2)  DEFAULT NULL            COMMENT '总分=平时*权重+考试*权重',
    gpa             DECIMAL(3,2)  DEFAULT NULL            COMMENT '单科绩点',
    status          ENUM('draft','submitted','audited') NOT NULL DEFAULT 'draft'
                                                        COMMENT '草稿/已提交/已审核',
    audited_by      INT           DEFAULT NULL            COMMENT '审核人 user_id',
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                                                        COMMENT '更新时间',
    PRIMARY KEY (grade_id),
    UNIQUE KEY uk_enrollment (enrollment_id),
    KEY idx_status (status),
    KEY idx_auditor (audited_by),
    CONSTRAINT fk_grade_enroll FOREIGN KEY (enrollment_id) REFERENCES enrollment (enrollment_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_grade_auditor FOREIGN KEY (audited_by) REFERENCES `user` (user_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_regular CHECK (regular_score IS NULL OR (regular_score BETWEEN 0 AND 100)),
    CONSTRAINT chk_exam    CHECK (exam_score    IS NULL OR (exam_score    BETWEEN 0 AND 100)),
    CONSTRAINT chk_total   CHECK (total_score   IS NULL OR (total_score   BETWEEN 0 AND 100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩表';

-- =============================================================
-- 12. gpa_rule  绩点规则
-- =============================================================
CREATE TABLE gpa_rule (
    rule_id    INT           NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    min_score  DECIMAL(5,2)  NOT NULL                COMMENT '区间下限(含)',
    max_score  DECIMAL(5,2)  NOT NULL                COMMENT '区间上限(不含,最高100含)',
    gpa        DECIMAL(3,2)  NOT NULL                COMMENT '对应绩点',
    PRIMARY KEY (rule_id),
    KEY idx_score_range (min_score, max_score),
    CONSTRAINT chk_score_range CHECK (min_score >= 0 AND max_score > min_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分数→绩点映射表';

SET FOREIGN_KEY_CHECKS = 1;
