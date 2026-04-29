package com.school.mgmt.dto.stats;

import java.util.List;

/**
 * stat-T2 单门课成绩分布。Service 层补全 5 个桶(没数据的 count=0)。
 */
public class GradeDistributionVO {

    private Integer offeringId;
    private String  courseName;
    private Long    auditedCount;
    private List<GradeBucketVO> buckets;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Long getAuditedCount() { return auditedCount; }
    public void setAuditedCount(Long auditedCount) { this.auditedCount = auditedCount; }

    public List<GradeBucketVO> getBuckets() { return buckets; }
    public void setBuckets(List<GradeBucketVO> buckets) { this.buckets = buckets; }
}
