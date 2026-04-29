package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.dto.teacher.GradeBatchResult;
import com.school.mgmt.dto.teacher.GradeUpsertRequest;
import com.school.mgmt.dto.teacher.StudentInOfferingVO;
import com.school.mgmt.dto.teacher.TeacherOfferingVO;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.TeacherGradeService;
import com.school.mgmt.service.TeacherOfferingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * teacher
 *
 * <p>教师端业务接口,4 接口:我开的课 / 选课名单 / 批量录成绩 / 提交成绩。
 * 类级 @RequiresRole(TEACHER) 与 Service 层 requireRole 双保险。
 *
 * <p><b>权限要求:</b>仅教师
 * <p><b>错误码段:</b>5001-5005(成绩录入段)
 *
 * @author school-mgmt
 * @since Step 4a
 */
@RestController
@RequestMapping("/api/teacher")
@RequiresRole(Role.TEACHER)
public class TeacherController {

    @Autowired
    private TeacherOfferingService offeringService;

    @Autowired
    private TeacherGradeService gradeService;

    /**
     * tea-1:GET /api/teacher/offerings?semester_id={int,选填}
     * TODO: SemesterService 建好后,semester_id 为 null 时 fallback 到当前学期
     */
    @GetMapping("/offerings")
    public Result<List<TeacherOfferingVO>> listMyOfferings(
            @RequestParam(value = "semester_id", required = false) Integer semesterId
    ) {
        return Result.ok(offeringService.listMyOfferings(semesterId));
    }

    /**
     * tea-2:GET /api/teacher/offerings/{offering_id}/students
     * 看某门课的选课名单。Service 内会校验该 offering 必须属于当前登录教师,
     * 不存在 → 9002,不属我 → 1004。
     */
    @GetMapping("/offerings/{offering_id}/students")
    public Result<PageResponse<StudentInOfferingVO>> listStudents(
            @PathVariable("offering_id") Integer offeringId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize
    ) {
        return Result.ok(offeringService.listStudentsInOffering(offeringId, keyword, page, pageSize));
    }

    /**
     * tea-3:PUT /api/teacher/offerings/{offering_id}/grades
     * 批量录入或修改成绩。整体一个事务,单条独立成败,失败收集到 fails。
     * 顶层错误(1004 / 9001 / 9002 / 5001)由 Service 抛出由 GlobalExceptionHandler 兜底。
     */
    @PutMapping("/offerings/{offering_id}/grades")
    public Result<GradeBatchResult> upsertGrades(
            @PathVariable("offering_id") Integer offeringId,
            @RequestBody GradeUpsertRequest req
    ) {
        return Result.ok(gradeService.upsertGrades(offeringId, req));
    }

    /**
     * tea-4:POST /api/teacher/offerings/{offering_id}/grades/submit
     * 整门课提交(draft → submitted)。原子操作,任一校验失败整体回滚。
     */
    @PostMapping("/offerings/{offering_id}/grades/submit")
    public Result<Map<String, Object>> submitGrades(
            @PathVariable("offering_id") Integer offeringId
    ) {
        int count = gradeService.submitGrades(offeringId);
        Map<String, Object> data = new HashMap<>();
        data.put("submitted_count", count);
        return Result.ok(data);
    }
}
