package com.school.mgmt.dto.stats;

import java.math.BigDecimal;

/**
 * stat-S2 学分占比单桶,按 course_type 分组。
 *   course_type ENUM('required','elective','general','practical')
 */
public class CreditsBucketVO {

    private String     courseType;
    private BigDecimal credits;
    private BigDecimal ratio;

    public CreditsBucketVO() {}

    public CreditsBucketVO(String courseType, BigDecimal credits, BigDecimal ratio) {
        this.courseType = courseType;
        this.credits = credits;
        this.ratio = ratio;
    }

    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public BigDecimal getRatio() { return ratio; }
    public void setRatio(BigDecimal ratio) { this.ratio = ratio; }
}
