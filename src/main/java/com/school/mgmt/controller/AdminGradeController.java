package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.AdminGradeDetailVO;
import com.school.mgmt.dto.admin.AdminGradePendingVO;
import com.school.mgmt.dto.admin.GradeRejectDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminGradeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * admin - grade audit
 *
 * <p>成绩审核(<b>作业 §8 命门</b>),4 接口:待审列表 / 单门课明细 / 审核通过 / 打回。
 * 审核走<b>双重防御</b>:Service 显式 CALL recalc_student_gpa 主路径 +
 * 触发器 trg_grade_audit_recalc AFTER UPDATE 兜底,即使绕过应用层 student.gpa 也保持一致。
 * audited 是终态,reject 仅作用于 submitted。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>5006-5008(审核专属)
 *
 * @author school-mgmt
 * @since Step 4b-3-①
 */
@RestController
@RequestMapping("/api/admin")
@RequiresRole(Role.ADMIN)
public class AdminGradeController {

    @Autowired
    private AdminGradeService service;

    /** adm-G1 待审核成绩列表(只显示 submitted_count > 0 的 offerings)。*/
    @GetMapping("/grades/pending")
    public Result<PageResponse<AdminGradePendingVO>> listPending(
            @RequestParam(value = "semester_id", required = false) Integer semesterId,
            @RequestParam(value = "page",        required = false, defaultValue = "1")  Integer page,
            @RequestParam(value = "page_size",   required = false, defaultValue = "20") Integer pageSize
    ) {
        return Result.ok(service.listPending(semesterId, page, pageSize));
    }

    /** adm-G2 某门课成绩明细。 */
    @GetMapping("/offerings/{offering_id}/grades")
    public Result<AdminGradeDetailVO> detail(@PathVariable("offering_id") Integer offeringId) {
        return Result.ok(service.detail(offeringId));
    }

    /** adm-G3 审核通过(双重防御主路径:Service 显式 CALL + 触发器兜底)。 */
    @PostMapping("/offerings/{offering_id}/grades/audit")
    public Result<Map<String, Object>> audit(@PathVariable("offering_id") Integer offeringId) {
        return Result.ok(service.audit(offeringId));
    }

    /** adm-G4 打回(只动 submitted,不能动 audited 终态)。 */
    @PostMapping("/offerings/{offering_id}/grades/reject")
    public Result<Map<String, Object>> reject(@PathVariable("offering_id") Integer offeringId,
                                              @RequestBody(required = false) @Valid GradeRejectDTO dto) {
        String reason = dto == null ? null : dto.getReason();
        return Result.ok(service.reject(offeringId, reason));
    }
}
