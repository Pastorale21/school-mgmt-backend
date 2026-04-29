package com.school.mgmt.dto.stats;

/**
 * stat-T2 单门课成绩分布桶。固定 5 个:[90,100] / [80,90) / [70,80) / [60,70) / [0,60)
 */
public class GradeBucketVO {

    private String  rangeLabel;
    private Integer minScore;
    private Integer maxScore;
    private Long    count;

    public GradeBucketVO() {}

    public GradeBucketVO(String rangeLabel, Integer minScore, Integer maxScore, Long count) {
        this.rangeLabel = rangeLabel;
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.count = count;
    }

    public String getRangeLabel() { return rangeLabel; }
    public void setRangeLabel(String rangeLabel) { this.rangeLabel = rangeLabel; }

    public Integer getMinScore() { return minScore; }
    public void setMinScore(Integer minScore) { this.minScore = minScore; }

    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
}
