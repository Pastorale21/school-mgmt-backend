package com.school.mgmt.dto.teacher;

import java.math.BigDecimal;

/**
 * tea-2 主查询行模型(Mapper ↔ Service 之间用,不暴露给前端)。
 *
 * Row 与 VO 字段基本一致,差别:
 *   isRetake 用 Integer 接(数据库 TINYINT 0/1),Service 层再转 Boolean。
 *   regular/exam/total_score 与 gradeStatus 在没录成绩时 LEFT JOIN 得 null,直接保留。
 */
public class StudentInOfferingRow {

    private Integer enrollmentId;
    private String studentId;
    private String name;
    private String className;
    private String majorName;
    private Integer isRetake;
    private BigDecimal regularScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private String gradeStatus;

    public Integer getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getMajorName() { return majorName; }
    public void setMajorName(String majorName) { this.majorName = majorName; }

    public Integer getIsRetake() { return isRetake; }
    public void setIsRetake(Integer isRetake) { this.isRetake = isRetake; }

    public BigDecimal getRegularScore() { return regularScore; }
    public void setRegularScore(BigDecimal regularScore) { this.regularScore = regularScore; }

    public BigDecimal getExamScore() { return examScore; }
    public void setExamScore(BigDecimal examScore) { this.examScore = examScore; }

    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }

    public String getGradeStatus() { return gradeStatus; }
    public void setGradeStatus(String gradeStatus) { this.gradeStatus = gradeStatus; }
}
