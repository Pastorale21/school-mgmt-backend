package com.school.mgmt.dto.stats;

import java.math.BigDecimal;

/**
 * stat-A5 课程选课热度。聚合学期内同 course 的所有 offering。
 *   enroll_total / capacity_total 来自 SUM(co.current_count / co.capacity)
 *   fill_rate 在 Service 层算(分母 0 时返 0)
 */
public class CoursePopularityVO {

    private String     courseId;
    private String     courseName;
    private Long       enrollTotal;
    private Long       capacityTotal;
    private BigDecimal fillRate;

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Long getEnrollTotal() { return enrollTotal; }
    public void setEnrollTotal(Long enrollTotal) { this.enrollTotal = enrollTotal; }

    public Long getCapacityTotal() { return capacityTotal; }
    public void setCapacityTotal(Long capacityTotal) { this.capacityTotal = capacityTotal; }

    public BigDecimal getFillRate() { return fillRate; }
    public void setFillRate(BigDecimal fillRate) { this.fillRate = fillRate; }
}
