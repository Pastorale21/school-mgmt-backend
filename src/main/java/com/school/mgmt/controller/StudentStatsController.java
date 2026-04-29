package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.stats.CreditsByTypeVO;
import com.school.mgmt.dto.stats.GpaTrendVO;
import com.school.mgmt.dto.stats.RankInMajorVO;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.StudentStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * student - statistics
 *
 * <p>学生视角统计分析,3 接口:学期 GPA 趋势 / 各类型课程学分占比 /
 * 在专业的排名(MySQL 8.0 DENSE_RANK,同 GPA 共享名次,gpa IS NULL 兜底)。
 * student_id 从 UserContext 取,前端不可越权传他人 ID。
 *
 * <p><b>权限要求:</b>仅学生
 * <p><b>错误码段:</b>无业务错误码(全只读)
 *
 * @author school-mgmt
 * @since Step 4b-4
 */
@RestController
@RequestMapping("/api/student/stats")
@RequiresRole(Role.STUDENT)
public class StudentStatsController {

    @Autowired
    private StudentStatsService service;

    /** stat-S1 我的 GPA 学期趋势(按 start_date ASC,挂科 0 计入分母与 §8 一致)。 */
    @GetMapping("/gpa-trend")
    public Result<List<GpaTrendVO>> gpaTrend() {
        return Result.ok(service.gpaTrend());
    }

    /** stat-S2 各类型课程学分占比(audited only)。 */
    @GetMapping("/credits-by-type")
    public Result<CreditsByTypeVO> creditsByType() {
        return Result.ok(service.creditsByType());
    }

    /**
     * stat-S3 我在专业的排名(DENSE_RANK,同 GPA 共享名次)。
     * gpa IS NULL 时返回兜底空值(my_gpa/rank/percentile = null)。
     */
    @GetMapping("/rank-in-major")
    public Result<RankInMajorVO> rankInMajor() {
        return Result.ok(service.rankInMajor());
    }
}
