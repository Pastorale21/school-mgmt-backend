package com.school.mgmt.mapper;

import com.school.mgmt.dto.stats.CreditsBucketVO;
import com.school.mgmt.dto.stats.GpaTrendVO;
import com.school.mgmt.dto.stats.RankInMajorVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 4b-4 统计:学生视角。student_id 永远从 UserContext 取,不接受前端传(防越权)。
 */
public interface StudentStatsMapper {

    /** S1 学期 GPA 趋势。仅 audited grade,挂科 0 计入分母(与 §8 存储过程口径一致)。 */
    List<GpaTrendVO> gpaTrend(@Param("studentId") String studentId);

    /** S2 学分按 course_type 分组,仅 audited grade。Service 算 ratio + total。 */
    List<CreditsBucketVO> creditsByType(@Param("studentId") String studentId);

    /**
     * S3 排名(MySQL 8.0 DENSE_RANK 窗口函数)。
     * gpa IS NULL 的学生不参与排名(子查询 WHERE 过滤),Service 兜底返 my_gpa/rank/percentile=null
     */
    RankInMajorVO rankInMajor(@Param("studentId") String studentId);
}
