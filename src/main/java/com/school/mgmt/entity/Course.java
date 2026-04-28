package com.school.mgmt.entity;

import java.math.BigDecimal;

/**
 * 课程表实体。CHECK 约束:regularWeight + examWeight = 1.00。
 */
public class Course {

    private String courseId;
    private Integer deptId;
    private String courseName;
    private BigDecimal credits;
    private Integer hours;
    private String courseType;
    private BigDecimal regularWeight;
    private BigDecimal examWeight;

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public Integer getHours() { return hours; }
    public void setHours(Integer hours) { this.hours = hours; }

    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }

    public BigDecimal getRegularWeight() { return regularWeight; }
    public void setRegularWeight(BigDecimal regularWeight) { this.regularWeight = regularWeight; }

    public BigDecimal getExamWeight() { return examWeight; }
    public void setExamWeight(BigDecimal examWeight) { this.examWeight = examWeight; }
}
