package com.school.mgmt.dto.stats;

import java.math.BigDecimal;

/**
 * stat-A3 GPA 分布单桶。
 *   range_label  桶标签,如 "[3.7, 4.0]"(展示用)
 *   min_gpa / max_gpa  桶边界(数值)
 *   student_count  桶内人数
 *   ratio  student_count / total_students(0.0~1.0,4 位小数)
 */
public class GpaBucketVO {

    private String     rangeLabel;
    private BigDecimal minGpa;
    private BigDecimal maxGpa;
    private Long       studentCount;
    private BigDecimal ratio;

    public GpaBucketVO() {}

    public GpaBucketVO(String rangeLabel, BigDecimal minGpa, BigDecimal maxGpa,
                       Long studentCount, BigDecimal ratio) {
        this.rangeLabel = rangeLabel;
        this.minGpa = minGpa;
        this.maxGpa = maxGpa;
        this.studentCount = studentCount;
        this.ratio = ratio;
    }

    public String getRangeLabel() { return rangeLabel; }
    public void setRangeLabel(String rangeLabel) { this.rangeLabel = rangeLabel; }

    public BigDecimal getMinGpa() { return minGpa; }
    public void setMinGpa(BigDecimal minGpa) { this.minGpa = minGpa; }

    public BigDecimal getMaxGpa() { return maxGpa; }
    public void setMaxGpa(BigDecimal maxGpa) { this.maxGpa = maxGpa; }

    public Long getStudentCount() { return studentCount; }
    public void setStudentCount(Long studentCount) { this.studentCount = studentCount; }

    public BigDecimal getRatio() { return ratio; }
    public void setRatio(BigDecimal ratio) { this.ratio = ratio; }
}
