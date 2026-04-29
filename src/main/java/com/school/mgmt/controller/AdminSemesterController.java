package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.AdminSemesterVO;
import com.school.mgmt.dto.admin.SemesterCreateDTO;
import com.school.mgmt.dto.admin.SemesterPhaseUpdateDTO;
import com.school.mgmt.dto.admin.SemesterUpdateDTO;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminSemesterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * admin - semester
 *
 * <p>学期管理,5 接口:列表 / 新增 / 修改 / <b>设当前学期</b>(@Transactional + SELECT FOR UPDATE
 * 序列化并发)/ <b>切换 phase</b>(严格状态机 not_started → enrolling → teaching → grading → finished,
 * force=true 兜底)。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>3020 / 3021 / 3023 / 3030(学期专属)
 *
 * @author school-mgmt
 * @since Step 4b-2-①
 */
@RestController
@RequestMapping("/api/admin/semesters")
@RequiresRole(Role.ADMIN)
public class AdminSemesterController {

    @Autowired
    private AdminSemesterService service;

    @GetMapping
    public Result<List<AdminSemesterVO>> list() {
        return Result.ok(service.list());
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid SemesterCreateDTO dto) {
        service.create(dto);
        return Result.ok();
    }

    @PutMapping("/{semester_id}")
    public Result<Void> update(@PathVariable("semester_id") Integer semesterId,
                               @RequestBody @Valid SemesterUpdateDTO dto) {
        service.update(semesterId, dto);
        return Result.ok();
    }

    /** adm-S4:事务 + SELECT FOR UPDATE 设当前学期。请求体可为空。 */
    @PutMapping("/{semester_id}/current")
    public Result<Void> setCurrent(@PathVariable("semester_id") Integer semesterId) {
        service.setCurrent(semesterId);
        return Result.ok();
    }

    /** adm-S5:严格状态机切换 phase;force=true 跳过校验。 */
    @PutMapping("/{semester_id}/phase")
    public Result<Void> updatePhase(@PathVariable("semester_id") Integer semesterId,
                                    @RequestBody @Valid SemesterPhaseUpdateDTO dto) {
        boolean force = Boolean.TRUE.equals(dto.getForce());
        service.updatePhase(semesterId, dto.getPhase(), force);
        return Result.ok();
    }
}
