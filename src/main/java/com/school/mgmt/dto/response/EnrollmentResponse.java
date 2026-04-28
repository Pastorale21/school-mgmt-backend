package com.school.mgmt.dto.response;

/**
 * stu-4 选课响应体。
 * 接口文档约定 data 只返回 enrollment_id 一个字段。
 */
public class EnrollmentResponse {

    private Integer enrollmentId;

    public Integer getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Integer enrollmentId) {
        this.enrollmentId = enrollmentId;
    }
}
