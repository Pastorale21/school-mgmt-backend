package com.school.mgmt.mapper;

import com.school.mgmt.dto.stats.GradeBucketVO;
import com.school.mgmt.dto.stats.TeacherOfferingStatsVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 4b-4 统计:教师视角。teacher_id 永远从 UserContext 取,不接受前端传(防越权)。
 */
public interface TeacherStatsMapper {

    /** T1 我开的课统计。每个 offering 一行,聚合 enrollment + grade 多个子查询。 */
    List<TeacherOfferingStatsVO> myOfferingsStats(@Param("teacherId") String teacherId,
                                                  @Param("semesterId") Integer semesterId);

    /** T2 单门课成绩分布。前置已校验 offering 归属。Service 补全 5 桶。 */
    List<GradeBucketVO> gradeDistribution(@Param("offeringId") Integer offeringId);

    /** T2 该 offering audited 总数(供 VO 摘要)。 */
    long countAuditedByOffering(@Param("offeringId") Integer offeringId);
}
