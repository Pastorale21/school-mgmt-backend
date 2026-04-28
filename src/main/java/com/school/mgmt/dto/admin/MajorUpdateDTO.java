package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 修改专业。允许改 dept_id —— 现实里"专业转院系"少见但可能。
 * Service 在改 dept_id 时会重新校验 (新 dept_id, major_name) 唯一性。
 */
public class MajorUpdateDTO {

    @NotNull(message = "dept_id 不能为空")
    private Integer deptId;

    @NotBlank(message = "专业名不能为空")
    @Size(max = 64, message = "专业名长度不能超过 64")
    private String majorName;

    @NotNull(message = "totalCredits 不能为空")
    @DecimalMin(value = "0.0", message = "总学分不能为负")
    @DecimalMax(value = "999.9", message = "总学分超出 DECIMAL(5,1) 范围")
    private BigDecimal totalCredits;

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getMajorName() { return majorName; }
    public void setMajorName(String majorName) { this.majorName = majorName; }

    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }
}
