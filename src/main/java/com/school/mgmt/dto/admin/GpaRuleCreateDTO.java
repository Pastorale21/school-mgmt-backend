package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * adm-GR2 新增 GPA 规则。
 *
 * 字段级注解:
 *   - min_score / max_score 必填,> 0(min 可为 0,max 可越界 100 含 100 分)
 *   - gpa ∈ [0, 4.0]
 *   - 跨字段(min < max + 闭合 + 重叠 + 缝隙)由 Service 层校验
 */
public class GpaRuleCreateDTO {

    @NotNull(message = "min_score 不能为空")
    @DecimalMin(value = "0.00", message = "min_score 不能为负")
    @DecimalMax(value = "999.99", message = "min_score 不能超过 999.99")
    private BigDecimal minScore;

    @NotNull(message = "max_score 不能为空")
    @DecimalMin(value = "0.01", message = "max_score 必须 > 0")
    @DecimalMax(value = "999.99", message = "max_score 不能超过 999.99")
    private BigDecimal maxScore;

    @NotNull(message = "gpa 不能为空")
    @DecimalMin(value = "0.00", message = "gpa 不能为负")
    @DecimalMax(value = "4.00", message = "gpa 不能超过 4.00")
    private BigDecimal gpa;

    public BigDecimal getMinScore() { return minScore; }
    public void setMinScore(BigDecimal minScore) { this.minScore = minScore; }

    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }
}
