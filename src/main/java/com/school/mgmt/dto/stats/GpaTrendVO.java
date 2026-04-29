package com.school.mgmt.dto.stats;

import java.math.BigDecimal;

/**
 * stat-S1 学期 GPA 趋势单条。
 *   semester_gpa = SUM(gpa * credits) / SUM(credits) 仅 audited(挂科 0 计入分母,与 §8 存储过程口径一致)
 *   credits_earned = SUM(credits) 仅 audited(不排除挂科,与 student.total_credits 口径一致)
 */
public class GpaTrendVO {

    private Integer    semesterId;
    private String     semesterName;
    private BigDecimal semesterGpa;
    private BigDecimal creditsEarned;

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public BigDecimal getSemesterGpa() { return semesterGpa; }
    public void setSemesterGpa(BigDecimal semesterGpa) { this.semesterGpa = semesterGpa; }

    public BigDecimal getCreditsEarned() { return creditsEarned; }
    public void setCreditsEarned(BigDecimal creditsEarned) { this.creditsEarned = creditsEarned; }
}
