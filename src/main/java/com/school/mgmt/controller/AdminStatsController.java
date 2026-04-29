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
 * 4b-4 管理员统计:全校概览 / GPA 分布 / 院系排名 / 课程热度。
 *
 * 决策 6:挂在独立 stats controller(项目已用子模块拆 controller),不混进 AdminController stub。
 * 决策 1:统计只看 audited grade 和 selected/completed enrollment(由 mapper 层 WHERE 过滤)。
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
