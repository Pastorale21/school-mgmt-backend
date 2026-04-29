package com.school.mgmt.mapper;

import com.school.mgmt.dto.stats.CoursePopularityVO;
import com.school.mgmt.dto.stats.DeptGpaRankingVO;
import com.school.mgmt.dto.stats.GpaBucketVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 4b-4 统计:管理员视角。全部只读 SELECT,跨业务域聚合。
 *
 * 决策 1:统计只看 audited grade 和 selected/completed enrollment(排除 dropped / draft / submitted)
 */
public interface AdminStatsMapper {

    long countStudent();
    long countTeacher();
    long countCourse();
    long countOfferingBySemester(@Param("semesterId") Integer semesterId);

    /** A1 当前学期 selected+completed 数(排除 dropped)。 */
    long countActiveEnrollmentBySemester(@Param("semesterId") Integer semesterId);

    /** A1 当前学期已审核成绩数。 */
    long countAuditedGradeBySemester(@Param("semesterId") Integer semesterId);

    String findSemesterName(@Param("semesterId") Integer semesterId);

    /** A1 当前学期 id(用于默认参数)。 */
    Integer findCurrentSemesterId();

    /** A3 全校 GPA 分桶(SQL CASE 分组),DB 端可能少桶,Service 补全。*/
    List<GpaBucketVO> gpaDistribution();

    /** A4 院系 GPA 排名(JOIN dept→major→student)。 */
    List<DeptGpaRankingVO> deptGpaRanking();

    /** A5 课程选课热度 TOP N。fill_rate 在 Service 算。 */
    List<CoursePopularityVO> coursePopularity(@Param("semesterId") Integer semesterId,
                                              @Param("top") int top);
}
