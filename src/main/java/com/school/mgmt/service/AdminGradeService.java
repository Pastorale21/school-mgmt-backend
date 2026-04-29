package com.school.mgmt.service;

import com.school.mgmt.dto.admin.AdminGradeDetailVO;
import com.school.mgmt.dto.admin.AdminGradePendingVO;
import com.school.mgmt.dto.common.PageResponse;

import java.util.Map;

public interface AdminGradeService {

    /** adm-G1 待审核成绩列表(只显示 submitted_count > 0)。*/
    PageResponse<AdminGradePendingVO> listPending(Integer semesterId, Integer page, Integer pageSize);

    /** adm-G2 某门课成绩明细。*/
    AdminGradeDetailVO detail(Integer offeringId);

    /**
     * adm-G3 审核通过。
     *
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)        offering 不存在
     *   GRADE_NOT_SUBMITTED(5006)        还有未 submit 的 enrollment
     *   GRADE_ALREADY_AUDITED(5007)      该 offering 已存在 audited grade(防重复)
     *
     * 双重防御:Service 显式 CALL recalc_student_gpa(主路径)+ 触发器自动 CALL(兜底)。
     *
     * @return Map<String, Object> 含 "audited_count" / "students_recalculated"
     */
    Map<String, Object> audit(Integer offeringId);

    /**
     * adm-G4 打回。
     *
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)
     *   GRADE_NOTHING_TO_REJECT(5008)   没有可打回的(全是 draft 或 audited)
     *
     * 决策 3:不允许把 audited 改回 draft —— SQL 层 WHERE status='submitted' 自然实现。
     */
    Map<String, Object> reject(Integer offeringId, String reason);
}
