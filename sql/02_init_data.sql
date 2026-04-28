-- =============================================================
-- 必备初始数据(项目运行的最小要求)
-- 包含:GPA规则、一个 admin 账号、当前学期
-- =============================================================

USE school_mgmt;

-- ---------- GPA 规则(国内常见 5 分制)----------
-- 区间约定:[min_score, max_score),最高 100 含
INSERT INTO gpa_rule (min_score, max_score, gpa) VALUES
    (90.00, 100.01, 4.0),   -- [90, 100]
    (85.00,  90.00, 3.7),   -- [85, 90)
    (82.00,  85.00, 3.3),
    (78.00,  82.00, 3.0),
    (75.00,  78.00, 2.7),
    (72.00,  75.00, 2.3),
    (68.00,  72.00, 2.0),
    (64.00,  68.00, 1.5),
    (60.00,  64.00, 1.0),
    ( 0.00,  60.00, 0.0);

-- ---------- 默认管理员账号 ----------
-- 用户名:admin
-- 密码:  Admin@123  (BCrypt 哈希,cost=10)
-- ⚠️ 上线前必须改密码!这只是初始化用,生产环境应该禁用或重置
INSERT INTO `user` (username, password_hash, role, email, status) VALUES
    ('admin', '$2b$10$Q5u/iL3ZqOAt8XU.Dn1LTexGW6IH.ueJRGhEj5iRIGAdTCbVshkDK', 'admin', 'admin@school.edu', 1);

-- ---------- 当前学期 ----------
-- 创建一个春季学期,处于"选课"阶段,方便后面调试
INSERT INTO semester (semester_name, start_date, end_date, phase, is_current) VALUES
    ('2025-2026-2', '2026-02-23', '2026-07-12', 'enrolling', 1);
