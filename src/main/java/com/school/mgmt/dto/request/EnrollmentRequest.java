package com.school.mgmt.dto.request;

import jakarta.validation.constraints.NotNull;

/**
 * stu-4 选课请求体。
 * Jackson 全局 SNAKE_CASE 策略会把 JSON 的 offering_id 自动映射到 offeringId。
 */
public class EnrollmentRequest {

    @NotNull(message = "offering_id 不能为空")
    private Integer offeringId;

    public Integer getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(Integer offeringId) {
        this.offeringId = offeringId;
    }
}
