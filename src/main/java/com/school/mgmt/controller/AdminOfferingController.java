package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.AdminOfferingVO;
import com.school.mgmt.dto.admin.OfferingCreateDTO;
import com.school.mgmt.dto.admin.OfferingUpdateDTO;
import com.school.mgmt.dto.admin.ScheduleCreateDTO;
import com.school.mgmt.dto.admin.ScheduleUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminOfferingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * admin - offering &amp; schedule
 *
 * <p>开课 + 排课管理,7 接口:offering 列表 / 新增(嵌套 schedules)/ 修改 / 删除 +
 * schedule 加 / 改 / 删。<b>时间冲突</b>走 SQL 三维区间相交(教师 + 教室 双向校验);
 * <b>phase × 操作矩阵</b>:除改 capacity 在 enrolling 也允许外,其他全限定 not_started。
 * 路由分两组:/api/admin/offerings(offering CRUD + O5 加 schedule)/ /api/admin/schedules/{id}(O6/O7)。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>3001-3003(时间冲突)+ 3040-3043(offering 专属)
 *
 * @author school-mgmt
 * @since Step 4b-2-②
 */
@RestController
@RequestMapping("/api/admin")
@RequiresRole(Role.ADMIN)
public class AdminOfferingController {

    @Autowired
    private AdminOfferingService service;

    @GetMapping("/offerings")
    public Result<PageResponse<AdminOfferingVO>> list(
            @RequestParam(value = "semester_id", required = false) Integer semesterId,
            @RequestParam(value = "course_id",   required = false) String  courseId,
            @RequestParam(value = "teacher_id",  required = false) String  teacherId,
            @RequestParam(value = "keyword",     required = false) String  keyword,
            @RequestParam(value = "page",        required = false, defaultValue = "1")  Integer page,
            @RequestParam(value = "page_size",   required = false, defaultValue = "20") Integer pageSize
    ) {
        return Result.ok(service.list(semesterId, courseId, teacherId, keyword, page, pageSize));
    }

    @PostMapping("/offerings")
    public Result<Map<String, Object>> create(@RequestBody @Valid OfferingCreateDTO dto) {
        Integer id = service.create(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("offering_id", id);
        return Result.ok(data);
    }

    @PutMapping("/offerings/{offering_id}")
    public Result<Void> update(@PathVariable("offering_id") Integer offeringId,
                               @RequestBody @Valid OfferingUpdateDTO dto) {
        service.update(offeringId, dto);
        return Result.ok();
    }

    @DeleteMapping("/offerings/{offering_id}")
    public Result<Void> delete(@PathVariable("offering_id") Integer offeringId) {
        service.delete(offeringId);
        return Result.ok();
    }

    @PostMapping("/offerings/{offering_id}/schedules")
    public Result<Map<String, Object>> addSchedule(
            @PathVariable("offering_id") Integer offeringId,
            @RequestBody @Valid ScheduleCreateDTO dto) {
        Integer id = service.addSchedule(offeringId, dto);
        Map<String, Object> data = new HashMap<>();
        data.put("schedule_id", id);
        return Result.ok(data);
    }

    @PutMapping("/schedules/{schedule_id}")
    public Result<Void> updateSchedule(@PathVariable("schedule_id") Integer scheduleId,
                                       @RequestBody @Valid ScheduleUpdateDTO dto) {
        service.updateSchedule(scheduleId, dto);
        return Result.ok();
    }

    @DeleteMapping("/schedules/{schedule_id}")
    public Result<Void> deleteSchedule(@PathVariable("schedule_id") Integer scheduleId) {
        service.deleteSchedule(scheduleId);
        return Result.ok();
    }
}
