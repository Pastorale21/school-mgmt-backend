package com.school.mgmt.dto.stats;

import java.math.BigDecimal;
import java.util.List;

/**
 * stat-S2 各类型课程学分占比。仅含 audited grade 的课。
 */
public class CreditsByTypeVO {

    private BigDecimal totalCredits;
    private List<CreditsBucketVO> buckets;

    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }

    public List<CreditsBucketVO> getBuckets() { return buckets; }
    public void setBuckets(List<CreditsBucketVO> buckets) { this.buckets = buckets; }
}
