package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * adm-GR3 修改 GPA 规则。三字段全部必填(整段替换语义,不支持部分更新)。
 */
public class GpaRuleUpdateDTO {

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
