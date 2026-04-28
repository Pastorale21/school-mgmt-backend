package com.school.mgmt.mapper;

import com.school.mgmt.dto.teacher.EnrollmentWithGradeRow;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 教师批量录成绩使用的 Mapper。
 * 跟现有 GradeMapper 职责切开:GradeMapper 承担学生视角的查询(stu-7 等),
 * TeacherGradeMapper 承担教师录入路径(预加载 + upsert)。
 */
public interface TeacherGradeMapper {

    /**
     * 预加载:批量查 enrollment + grade 状态(LEFT JOIN),并按 offering 过滤。
     * 同时带 offering_id 过滤是关键:用户传错 enrollment_id(属于别的 offering)
     * 时这里查不到,Service 自然报"不属于此开课"。
     */
    List<EnrollmentWithGradeRow> findEnrollmentsWithGrade(
            @Param("offeringId") Integer offeringId,
            @Param("enrollmentIds") List<Integer> enrollmentIds);

    /** 单条 upsert:存在则覆盖 + 状态强制回 draft;不存在则插入新 draft 行。 */
    int upsert(@Param("enrollmentId") Integer enrollmentId,
               @Param("regularScore") BigDecimal regularScore,
               @Param("examScore") BigDecimal examScore,
               @Param("totalScore") BigDecimal totalScore,
               @Param("gpa") BigDecimal gpa);

    /**
     * tea-4 用:查这门课所有有效选课(status != 'dropped')+ 对应 grade 状态。
     * LEFT JOIN — grade 没录则 gradeStatus 为 null,Service 据此判 5004。
     */
    List<EnrollmentWithGradeRow> findAllEnrollmentsWithGrade(
            @Param("offeringId") Integer offeringId);

    /**
     * tea-4 用:把这门课所有 status='draft' 的 grade 转为 'submitted',返回 affected_rows。
     * SQL 里 g.status='draft' 是防御条件 —— 即使并发或漏校验,也不会误回退 submitted/audited。
     */
    int submitGradesByOffering(@Param("offeringId") Integer offeringId);
}
