package com.school.mgmt.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * stu-7 顶层。totalCredits / gpa 取自 student 表的冗余字段。
 */
public class MyGradesResponse {

    private BigDecimal totalCredits;
    private BigDecimal gpa;
    private List<SemesterGrades> semesters;

    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }

    public List<SemesterGrades> getSemesters() { return semesters; }
    public void setSemesters(List<SemesterGrades> semesters) { this.semesters = semesters; }
}
