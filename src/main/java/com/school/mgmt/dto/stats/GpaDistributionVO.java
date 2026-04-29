package com.school.mgmt.dto.stats;

import java.util.List;

/**
 * stat-A3 全校 GPA 分布。
 * buckets 永远 5 个(Service 层补全空桶,前端画图整齐)。
 */
public class GpaDistributionVO {

    private Long totalStudents;
    private List<GpaBucketVO> buckets;

    public Long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(Long totalStudents) { this.totalStudents = totalStudents; }

    public List<GpaBucketVO> getBuckets() { return buckets; }
    public void setBuckets(List<GpaBucketVO> buckets) { this.buckets = buckets; }
}
