package com.school.mgmt.dto.admin;

import java.math.BigDecimal;

/**
 * adm-G1 待审核成绩列表项。按 offering 聚合。
 *
 * status_summary 由 Service 层算:
 *   "all_submitted"  全员已提交
 *   "partial"        部分提交
 *   "audited"        已审核(理论上不应出现在待审列表;查 audited_count 兜底)
 *   其他逻辑跨语义时,Service 兜底为 "partial"
 */
public class AdminGradePendingVO {

    private Integer    offeringId;
    private String     courseId;
    private String     courseName;
    private BigDecimal credits;
    private String     teacherId;
    private String     teacherName;
    private Integer    semesterId;
    private String     semesterName;
    private Integer    studentCount;
    private Integer    gradedCount;
    private Integer    submittedCount;
    private String     statusSummary;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }

    public Integer getGradedCount() { return gradedCount; }
    public void setGradedCount(Integer gradedCount) { this.gradedCount = gradedCount; }

    public Integer getSubmittedCount() { return submittedCount; }
    public void setSubmittedCount(Integer submittedCount) { this.submittedCount = submittedCount; }

    public String getStatusSummary() { return statusSummary; }
    public void setStatusSummary(String statusSummary) { this.statusSummary = statusSummary; }
}
