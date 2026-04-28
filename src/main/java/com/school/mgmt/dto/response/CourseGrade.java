package com.school.mgmt.dto.response;

import java.math.BigDecimal;

/**
 * stu-7 单科成绩。三项分数任一可能为 null,Jackson NON_NULL 不输出。
 */
public class CourseGrade {

    private String courseName;
    private BigDecimal credits;
    private String courseType;
    private BigDecimal regularScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gpa;
    private Boolean isRetake;
    private String status;

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }

    public BigDecimal getRegularScore() { return regularScore; }
    public void setRegularScore(BigDecimal regularScore) { this.regularScore = regularScore; }

    public BigDecimal getExamScore() { return examScore; }
    public void setExamScore(BigDecimal examScore) { this.examScore = examScore; }

    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }

    public Boolean getIsRetake() { return isRetake; }
    public void setIsRetake(Boolean isRetake) { this.isRetake = isRetake; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
