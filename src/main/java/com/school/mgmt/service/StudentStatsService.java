package com.school.mgmt.service;

import com.school.mgmt.dto.stats.CreditsByTypeVO;
import com.school.mgmt.dto.stats.GpaTrendVO;
import com.school.mgmt.dto.stats.RankInMajorVO;

import java.util.List;

public interface StudentStatsService {

    /** S1 学期 GPA 趋势。studentId 从 UserContext 取。 */
    List<GpaTrendVO> gpaTrend();

    /** S2 各类型课程学分占比。 */
    CreditsByTypeVO creditsByType();

    /** S3 在专业内排名(DENSE_RANK)。gpa IS NULL 时返回兜底空值。 */
    RankInMajorVO rankInMajor();
}
