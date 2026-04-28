package com.school.mgmt.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * stu-7 一个学期的成绩集合 + 学期 GPA(Java 层算)。
 */
public class SemesterGrades {

    private Integer semesterId;
    private String semesterName;
    private BigDecimal semesterGpa;
    private List<CourseGrade> courses;

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public BigDecimal getSemesterGpa() { return semesterGpa; }
    public void setSemesterGpa(BigDecimal semesterGpa) { this.semesterGpa = semesterGpa; }

    public List<CourseGrade> getCourses() { return courses; }
    public void setCourses(List<CourseGrade> courses) { this.courses = courses; }
}
