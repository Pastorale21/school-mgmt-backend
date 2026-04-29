package com.school.mgmt.dto.stats;

/**
 * stat-A1 全校概览。一次返回 7 个 COUNT,前端做 dashboard。
 */
public class StatsOverviewVO {

    private Long studentTotal;
    private Long teacherTotal;
    private Long courseTotal;
    private Long offeringTotal;
    private Long enrollmentTotal;
    private Long auditedGradeTotal;
    private String currentSemesterName;

    public Long getStudentTotal() { return studentTotal; }
    public void setStudentTotal(Long studentTotal) { this.studentTotal = studentTotal; }

    public Long getTeacherTotal() { return teacherTotal; }
    public void setTeacherTotal(Long teacherTotal) { this.teacherTotal = teacherTotal; }

    public Long getCourseTotal() { return courseTotal; }
    public void setCourseTotal(Long courseTotal) { this.courseTotal = courseTotal; }

    public Long getOfferingTotal() { return offeringTotal; }
    public void setOfferingTotal(Long offeringTotal) { this.offeringTotal = offeringTotal; }

    public Long getEnrollmentTotal() { return enrollmentTotal; }
    public void setEnrollmentTotal(Long enrollmentTotal) { this.enrollmentTotal = enrollmentTotal; }

    public Long getAuditedGradeTotal() { return auditedGradeTotal; }
    public void setAuditedGradeTotal(Long auditedGradeTotal) { this.auditedGradeTotal = auditedGradeTotal; }

    public String getCurrentSemesterName() { return currentSemesterName; }
    public void setCurrentSemesterName(String currentSemesterName) { this.currentSemesterName = currentSemesterName; }
}
