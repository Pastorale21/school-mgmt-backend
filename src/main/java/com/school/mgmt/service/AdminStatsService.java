package com.school.mgmt.service;

import com.school.mgmt.dto.stats.CoursePopularityVO;
import com.school.mgmt.dto.stats.DeptGpaRankingVO;
import com.school.mgmt.dto.stats.GpaDistributionVO;
import com.school.mgmt.dto.stats.StatsOverviewVO;

import java.util.List;

public interface AdminStatsService {

    StatsOverviewVO overview(Integer semesterId);

    GpaDistributionVO gpaDistribution();

    List<DeptGpaRankingVO> deptGpaRanking();

    /** top 默认 10,max 50。semester 默认当前学期。 */
    List<CoursePopularityVO> coursePopularity(Integer semesterId, Integer top);
}
