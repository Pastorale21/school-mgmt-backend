package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.AdminGradeDetailVO;
import com.school.mgmt.dto.admin.AdminGradePendingVO;
import com.school.mgmt.dto.admin.AdminGradeRowVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * adm-G1~G4 管理员视角的成绩审核 mapper。
 *
 * 含调存储过程(callRecalcStudentGpa,statementType=CALLABLE)—— 这是
 * 4b-3-① 双重防御的主路径(显式 CALL),与触发器 trg_grade_audit_recalc 共同保证
 * student.gpa 在 grade.status 跨入 audited 时同步。
 */
public interface AdminGradeMapper {

    long countPending(@Param("semesterId") Integer semesterId);

    List<AdminGradePendingVO> listPending(@Param("semesterId") Integer semesterId,
                                          @Param("offset") int offset,
                                          @Param("limit") int limit);

    /** G2 offering meta(JOIN course/teacher/semester 拿 name)。*/
    AdminGradeDetailVO.OfferingMeta findOfferingMeta(@Param("offeringId") Integer offeringId);

    /** G2 该 offering 下所有 enrollment + grade(LEFT JOIN,grade 可能 null)。*/
    List<AdminGradeRowVO> listGradesByOffering(@Param("offeringId") Integer offeringId);

    /** G3 校验:还有多少 selected enrollment 没有 submitted grade。*/
    int countNotSubmitted(@Param("offeringId") Integer offeringId);

    /** G3 防重复:该 offering 是否已有 audited grade。*/
    int countAudited(@Param("offeringId") Integer offeringId);

    /** G3 主路径:把该 offering 所有 submitted grade 转 audited(防御条件 status='submitted')。*/
    int batchAudit(@Param("offeringId") Integer offeringId,
                   @Param("auditedBy") Integer auditedBy);

    /** G3 主路径:把该 offering 所有 enrollment 转 completed(只动 status='selected')。*/
    int batchCompleteEnrollments(@Param("offeringId") Integer offeringId);

    /** G3 主路径:聚合该 offering 涉及的不重复 student_id。*/
    List<String> distinctStudentIdsByOffering(@Param("offeringId") Integer offeringId);

    /** G4 打回:只把 submitted 转 draft。*/
    int batchReject(@Param("offeringId") Integer offeringId);

    /** offering 是否存在(G2/G3/G4 顶层校验)。*/
    int countOffering(@Param("offeringId") Integer offeringId);

    /**
     * 调存储过程 recalc_student_gpa(student_id)。
     * statementType=CALLABLE,JDBC 走 {call ...} 协议。
     */
    void callRecalcStudentGpa(@Param("studentId") String studentId);
}
