package com.school.mgmt.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩表实体。
 * status: draft → submitted → audited
 * 只有 audited 才对学生可见。
 */
public class Grade {

    private Integer gradeId;
    private Integer enrollmentId;
    private BigDecimal regularScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gpa;
    private String status;
    private Integer auditedBy;
    private LocalDateTime updatedAt;

    public Integer getGradeId() { return gradeId; }
    public void setGradeId(Integer gradeId) { this.gradeId = gradeId; }

    public Integer getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

    public BigDecimal getRegularScore() { return regularScore; }
    public void setRegularScore(BigDecimal regularScore) { this.regularScore = regularScore; }

    public BigDecimal getExamScore() { return examScore; }
    public void setExamScore(BigDecimal examScore) { this.examScore = examScore; }

    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getAuditedBy() { return auditedBy; }
    public void setAuditedBy(Integer auditedBy) { this.auditedBy = auditedBy; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
