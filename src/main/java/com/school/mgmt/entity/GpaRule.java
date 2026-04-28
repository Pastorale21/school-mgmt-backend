package com.school.mgmt.entity;

import java.math.BigDecimal;

/**
 * gpa_rule 表实体。分数→绩点的区间映射。
 * 区间约定:min_score 含,max_score 不含;最高那条 max_score=100 时含。
 */
public class GpaRule {

    private Integer ruleId;
    private BigDecimal minScore;
    private BigDecimal maxScore;
    private BigDecimal gpa;

    public Integer getRuleId() { return ruleId; }
    public void setRuleId(Integer ruleId) { this.ruleId = ruleId; }

    public BigDecimal getMinScore() { return minScore; }
    public void setMinScore(BigDecimal minScore) { this.minScore = minScore; }

    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }

    public BigDecimal getGpa() { return gpa; }
    public void setGpa(BigDecimal gpa) { this.gpa = gpa; }
}
