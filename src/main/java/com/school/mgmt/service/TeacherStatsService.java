package com.school.mgmt.service;

import com.school.mgmt.dto.stats.GradeDistributionVO;
import com.school.mgmt.dto.stats.TeacherOfferingStatsVO;

import java.util.List;

public interface TeacherStatsService {

    /** T1 我开的课统计。teacherId 从 UserContext 取,semester 默认当前学期。 */
    List<TeacherOfferingStatsVO> myOfferingsStats(Integer semesterId);

    /**
     * T2 单门课成绩分布。
     * 错误码:
     *   FORBIDDEN(1004)  offering 不属于当前 teacher(复用 TeacherOfferingService.assertOfferingOwnedByMe)
     *   RESOURCE_NOT_FOUND(9002)  offering 不存在(同上抛)
     */
    GradeDistributionVO gradeDistribution(Integer offeringId);
}
