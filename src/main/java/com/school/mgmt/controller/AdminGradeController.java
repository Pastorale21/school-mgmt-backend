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
 * adm-G1~G4 成绩审核。类级 @RequiresRole(ADMIN)。
 *
 * G1/G3/G4 路由都用 /api/admin/...,G2 复用 /api/admin/offerings/{id}/grades 风格,
 * 与 4b-2 的 admin offering 路由族保持一致。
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
