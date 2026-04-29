package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.stats.CoursePopularityVO;
import com.school.mgmt.dto.stats.DeptGpaRankingVO;
import com.school.mgmt.dto.stats.GpaDistributionVO;
import com.school.mgmt.dto.stats.StatsOverviewVO;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * admin - statistics
 *
 * <p>管理员视角统计分析,4 接口:全校概览 dashboard / GPA 分布直方图(5 桶)/
 * 各院系 GPA 排名 / 课程选课热度 TOP N。统一口径:只算 audited grade 和
 * selected/completed enrollment,排除 dropped / draft / submitted。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>无业务错误码(全只读)
 *
 * @author school-mgmt
 * @since Step 4b-4
 */
@RestController
@RequestMapping("/api/admin/stats")
@RequiresRole(Role.ADMIN)
public class AdminStatsController {

    @Autowired
    private AdminStatsService service;

    /** stat-A1 全校概览 dashboard。semester 默认当前学期。 */
    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview(
            @RequestParam(value = "semester_id", required = false) Integer semesterId
    ) {
        return Result.ok(service.overview(semesterId));
    }

    /** stat-A3 全校 GPA 分布(5 桶,Service 补全空桶)。 */
    @GetMapping("/gpa-distribution")
    public Result<GpaDistributionVO> gpaDistribution() {
        return Result.ok(service.gpaDistribution());
    }

    /** stat-A4 各院系 GPA 排名(默认 ORDER BY avg_gpa DESC)。 */
    @GetMapping("/dept-gpa-ranking")
    public Result<List<DeptGpaRankingVO>> deptGpaRanking() {
        return Result.ok(service.deptGpaRanking());
    }

    /** stat-A5 课程选课热度 TOP N(top 默认 10,max 50)。 */
    @GetMapping("/course-popularity")
    public Result<List<CoursePopularityVO>> coursePopularity(
            @RequestParam(value = "semester_id", required = false) Integer semesterId,
            @RequestParam(value = "top",         required = false, defaultValue = "10") Integer top
    ) {
        return Result.ok(service.coursePopularity(semesterId, top));
    }
}
