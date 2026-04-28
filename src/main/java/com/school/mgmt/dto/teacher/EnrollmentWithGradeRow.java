package com.school.mgmt.dto.teacher;

/**
 * tea-3 预加载结果行:enrollment + grade(LEFT JOIN)状态摘要。
 * gradeStatus 在 grade 行不存在时为 null,Service processOne 用 null 区分"还没录过"。
 *
 * Mapper SQL 同时按 offering_id 过滤,所以拿到非 null 即等于"属于此 offering"。
 */
public class EnrollmentWithGradeRow {

    private Integer enrollmentId;
    private String enrollStatus;
    private String gradeStatus;

    public Integer getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getEnrollStatus() { return enrollStatus; }
    public void setEnrollStatus(String enrollStatus) { this.enrollStatus = enrollStatus; }

    public String getGradeStatus() { return gradeStatus; }
    public void setGradeStatus(String gradeStatus) { this.gradeStatus = gradeStatus; }
}
