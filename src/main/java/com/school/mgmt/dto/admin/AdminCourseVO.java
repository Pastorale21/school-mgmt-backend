package com.school.mgmt.dto.admin;

import java.math.BigDecimal;

/**
 * adm-C1 列表项 / C2 详情共用 VO。
 *   - dept_name 来自 JOIN department
 *   - offering_count 子查询(course_offering)—— 沿用 4b-1 范式,与院系列表的 major/teacher/course 计数同构
 */
public class AdminCourseVO {

    private String     courseId;
    private Integer    deptId;
    private String     deptName;
    private String     courseName;
    private BigDecimal credits;
    private Integer    hours;
    private String     courseType;
    private BigDecimal regularWeight;
    private BigDecimal examWeight;
    private Integer    offeringCount;

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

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

    public Integer getOfferingCount() { return offeringCount; }
    public void setOfferingCount(Integer offeringCount) { this.offeringCount = offeringCount; }
}
