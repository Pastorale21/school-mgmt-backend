package com.school.mgmt.entity;

import java.time.LocalDateTime;

/**
 * 选课表实体。
 * status: selected / dropped / completed
 * 唯一键 (student_id, offering_id) — 同一 offering 不能选两次,重修必须是不同学期的新 offering。
 */
public class Enrollment {

    private Integer enrollmentId;
    private String studentId;
    private Integer offeringId;
    private LocalDateTime enrollTime;
    private Integer isRetake;
    private String status;

    public Integer getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public LocalDateTime getEnrollTime() { return enrollTime; }
    public void setEnrollTime(LocalDateTime enrollTime) { this.enrollTime = enrollTime; }

    public Integer getIsRetake() { return isRetake; }
    public void setIsRetake(Integer isRetake) { this.isRetake = isRetake; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
