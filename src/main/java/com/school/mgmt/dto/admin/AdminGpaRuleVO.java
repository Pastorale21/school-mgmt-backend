package com.school.mgmt.dto.admin;

import java.math.BigDecimal;

/**
 * adm-GR1 列表项 / cache-snapshot 共用 VO。
 */
public class AdminGpaRuleVO {

    private Integer    ruleId;
    private BigDecimal minScore;
    private BigDecimal maxScore;
    private BigDecimal gpa;

    public AdminGpaRuleVO() {}

    public AdminGpaRuleVO(Integer ruleId, BigDecimal minScore, BigDecimal maxScore, BigDecimal gpa) {
        this.ruleId = ruleId;
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.gpa = gpa;
    }

    public Integer getRuleId() { return ruleId; }
    public void setRuleId(Integer ruleId) { this.ruleId = ruleId; }

    public BigDecimal getMinScore() { return minScore; }
    public void setMinScore(BigDecimal minScore) { this.minScore = minScore; }

    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }
}
