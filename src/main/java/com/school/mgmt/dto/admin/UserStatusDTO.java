package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * adm-U5 启停用。status: 1=启用 / 0=停用,与 user 表语义一致。
 */
public class UserStatusDTO {

    @NotNull(message = "status 不能为空")
    @Min(value = 0, message = "status 只能是 0 或 1")
    @Max(value = 1, message = "status 只能是 0 或 1")
    private Integer status;

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
