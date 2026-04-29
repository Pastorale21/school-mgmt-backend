-- =========================================================
-- 04_triggers_and_procs.sql
-- 作业要求 §8:1 个存储过程 + 1 个触发器
--
-- 架构(双重防御):
--   主路径   AdminGradeService 显式 CALL recalc_student_gpa(student_id)
--   兜底路径 trg_grade_audit_recalc 在 grade.status 跨入 audited 时自动 CALL
--
-- 算法口径与 Java GpaRuleCache 严格一致:
--   单科 gpa = 在 gpa_rule 中按 min_score 降序找首个 score >= min_score 的行
--   严格档:挂科 (gpa=0) 也计入分子分母
--
-- 部署:在 01/02/03 之后执行,可重入(开头 DROP IF EXISTS)
--
-- 文件用 $$ 作为统一语句分隔符;Python 应用脚本会:
--   1) 跳过 DELIMITER 指令行(纯客户端 hint)
--   2) 按 $$ 切分,逐条执行(MySQL 协议层不需要 DELIMITER)
-- 用 mysql CLI 跑也能识别(标准 DELIMITER 语义)
-- =========================================================

DELIMITER $$

USE school_mgmt$$

DROP PROCEDURE IF EXISTS recalc_student_gpa$$
DROP TRIGGER   IF EXISTS trg_grade_audit_recalc$$

-- ---------------------------------------------------------
-- 存储过程:recalc_student_gpa(student_id)
-- 重算指定学生的 student.total_credits 与 student.gpa
-- 算法:严格档(挂科 0 计入分母),所有 status='audited' 的 grade 都算
-- ---------------------------------------------------------
CREATE PROCEDURE recalc_student_gpa(IN p_student_id VARCHAR(20))
BEGIN
    DECLARE v_total_credits DECIMAL(8,2)  DEFAULT 0;
    DECLARE v_weighted_gpa  DECIMAL(10,4) DEFAULT 0;
    DECLARE v_final_gpa     DECIMAL(3,2)  DEFAULT 0;

    -- 累计该学生所有 audited 成绩(挂科也计入分母)
    SELECT
        COALESCE(SUM(c.credits), 0),
        COALESCE(SUM(g.gpa * c.credits), 0)
    INTO v_total_credits, v_weighted_gpa
    FROM grade g
    JOIN enrollment      e  ON e.enrollment_id = g.enrollment_id
    JOIN course_offering co ON co.offering_id  = e.offering_id
    JOIN course          c  ON c.course_id     = co.course_id
    WHERE e.student_id = p_student_id
      AND g.status     = 'audited';

    -- 计算 GPA(避免除零)
    IF v_total_credits > 0 THEN
        SET v_final_gpa = v_weighted_gpa / v_total_credits;
    ELSE
        SET v_final_gpa = 0;
    END IF;

    -- 写回 student 表
    UPDATE student
    SET total_credits = v_total_credits,
        gpa           = v_final_gpa
    WHERE student_id  = p_student_id;
END$$

-- ---------------------------------------------------------
-- 触发器:trg_grade_audit_recalc
-- AFTER UPDATE on grade,只在 OLD.status != 'audited' AND NEW.status = 'audited' 时触发
-- 通过 enrollment 反查 student_id 后 CALL 存储过程
-- 角色:兜底防御 —— 即使有人绕过 Service 层直接 SQL UPDATE grade,student.gpa 也保持一致
-- ---------------------------------------------------------
CREATE TRIGGER trg_grade_audit_recalc
AFTER UPDATE ON grade
FOR EACH ROW
BEGIN
    DECLARE v_student_id VARCHAR(20);

    IF (OLD.status <> 'audited') AND (NEW.status = 'audited') THEN
        SELECT e.student_id INTO v_student_id
        FROM enrollment e
        WHERE e.enrollment_id = NEW.enrollment_id;

        IF v_student_id IS NOT NULL THEN
            CALL recalc_student_gpa(v_student_id);
        END IF;
    END IF;
END$$

DELIMITER ;
