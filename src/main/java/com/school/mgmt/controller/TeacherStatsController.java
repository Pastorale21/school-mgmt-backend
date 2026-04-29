package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.stats.GradeDistributionVO;
import com.school.mgmt.dto.stats.TeacherOfferingStatsVO;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.TeacherStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 4b-4 教师统计:我开的课统计 + 单门课成绩分布。
 *
 * 安全:teacher_id 永远从 UserContext 取,不接受前端传(防越权)。
 * stat-T2 复用 4b-2 的 TeacherOfferingService.assertOfferingOwnedByMe 校验 offering 归属。
 */
@RestController
@RequestMapping("/api/teacher/stats")
@RequiresRole(Role.TEACHER)
public class TeacherStatsController {

    @Autowired
    private TeacherStatsService service;

    /** stat-T1 我开的课统计。semester 默认当前学期。 */
    @GetMapping("/my-offerings")
    public Result<List<TeacherOfferingStatsVO>> myOfferingsStats(
            @RequestParam(value = "semester_id", required = false) Integer semesterId
    ) {
        return Result.ok(service.myOfferingsStats(semesterId));
    }

    /** stat-T2 单门课成绩分布(5 桶补全)。越权抛 1004。 */
    @GetMapping("/grade-distribution/{offering_id}")
    public Result<GradeDistributionVO> gradeDistribution(
            @PathVariable("offering_id") Integer offeringId
    ) {
        return Result.ok(service.gradeDistribution(offeringId));
    }
}
