package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.Size;

/**
 * adm-G4 打回请求体。reason 暂不入库,只 log,作为日后扩展点
 * (可加 audit_log 表或 grade.reject_reason 字段)。
 */
public class GradeRejectDTO {

    @Size(max = 256, message = "reason 长度不能超过 256")
    private String reason;

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
