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
 * teacher - statistics
 *
 * <p>教师视角统计分析,2 接口:我开的课统计(每条 offering 含 enrolled / audited /
 * 平均 / 及格率 / 最高最低分)+ 单门课成绩分布(5 桶,Service 层补全空桶)。
 * teacher_id 从 UserContext 取,T2 复用 TeacherOfferingService.assertOfferingOwnedByMe 防越权。
 *
 * <p><b>权限要求:</b>仅教师
 * <p><b>错误码段:</b>无业务错误码(只读;越权返 1004)
 *
 * @author school-mgmt
 * @since Step 4b-4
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
