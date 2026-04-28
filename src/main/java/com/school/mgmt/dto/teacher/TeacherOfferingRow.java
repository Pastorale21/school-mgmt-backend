package com.school.mgmt.dto.teacher;

import java.math.BigDecimal;

/**
 * tea-1 主查询行模型(Mapper ↔ Service 之间用,不暴露给前端)。
 *
 * 主查询除了 offering + course 基础字段,还带 4 个 COUNT 子查询结果:
 *   enrollCnt     该 offering 选课人数(排除 dropped)
 *   gradeCnt      已有 grade 行的人数(任何 status)
 *   submittedCnt  grade.status='submitted' 的人数
 *   auditedCnt    grade.status='audited' 的人数
 *
 * Service 层据此推 grade_status,不暴露这 4 个 cnt 给前端。
 */
public class TeacherOfferingRow {

    private Integer offeringId;
    private String courseId;
    private String courseName;
    private Integer classSection;
    private BigDecimal credits;
    private Integer capacity;
    private Integer currentCount;
    private Integer enrollCnt;
    private Integer gradeCnt;
    private Integer submittedCnt;
    private Integer auditedCnt;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }

    public Integer getEnrollCnt() { return enrollCnt; }
    public void setEnrollCnt(Integer enrollCnt) { this.enrollCnt = enrollCnt; }

    public Integer getGradeCnt() { return gradeCnt; }
    public void setGradeCnt(Integer gradeCnt) { this.gradeCnt = gradeCnt; }

    public Integer getSubmittedCnt() { return submittedCnt; }
    public void setSubmittedCnt(Integer submittedCnt) { this.submittedCnt = submittedCnt; }

    public Integer getAuditedCnt() { return auditedCnt; }
    public void setAuditedCnt(Integer auditedCnt) { this.auditedCnt = auditedCnt; }
}
