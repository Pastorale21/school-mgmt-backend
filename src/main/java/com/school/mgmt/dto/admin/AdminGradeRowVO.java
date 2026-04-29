package com.school.mgmt.dto.admin;

import java.math.BigDecimal;

/**
 * adm-G2 单条 grade 行(按 enrollment 维度)。无 grade 行时 score / status 都为 null。
 */
public class AdminGradeRowVO {

    private Integer    enrollmentId;
    private String     studentId;
    private String     studentName;
    private BigDecimal regularScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gpa;
    private String     status;
    private Integer    isRetake;

    public Integer getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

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

    public Integer getIsRetake() { return isRetake; }
    public void setIsRetake(Integer isRetake) { this.isRetake = isRetake; }
}
