package com.school.mgmt.dto.stats;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;

/**
 * stat-T1 教师我开的课统计。每条对应一个 offering。
 *   audited_count = 0 时,avg/max/min/pass_rate 全为 null(SQL 端 AVG/MAX/MIN 自然 null,Service 不强填)
 */
public class TeacherOfferingStatsVO {

    private Integer    offeringId;
    private String     courseName;
    private Integer    classSection;
    private Long       enrolledCount;
    private Long       auditedCount;
    private BigDecimal avgTotalScore;
    private BigDecimal passRate;
    private BigDecimal maxScore;
    private BigDecimal minScore;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public Long getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(Long enrolledCount) { this.enrolledCount = enrolledCount; }

    public Long getAuditedCount() { return auditedCount; }
    public void setAuditedCount(Long auditedCount) { this.auditedCount = auditedCount; }

    public BigDecimal getAvgTotalScore() { return avgTotalScore; }
    public void setAvgTotalScore(BigDecimal avgTotalScore) { this.avgTotalScore = avgTotalScore; }

    public BigDecimal getPassRate() { return passRate; }
    public void setPassRate(BigDecimal passRate) { this.passRate = passRate; }

    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }

    public BigDecimal getMinScore() { return minScore; }
    public void setMinScore(BigDecimal minScore) { this.minScore = minScore; }

    /** Service 端用,不出 JSON。passing_count = 及格人数,用来算 pass_rate。 */
    @JsonIgnore
    private Long passingCount;
    public Long getPassingCount() { return passingCount; }
    public void setPassingCount(Long passingCount) { this.passingCount = passingCount; }
}
