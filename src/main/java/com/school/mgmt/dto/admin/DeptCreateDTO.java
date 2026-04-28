package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DeptCreateDTO {

    @NotBlank(message = "院系名不能为空")
    @Size(max = 64, message = "院系名长度不能超过 64")
    private String deptName;

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
}
