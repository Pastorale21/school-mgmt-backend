package com.school.mgmt.dto.stats;

import java.math.BigDecimal;

/**
 * stat-S3 学生在专业内排名。
 *   - DENSE_RANK,同 GPA 共享名次,后续不跳号
 *   - 学生 gpa IS NULL 时 my_gpa / rank / percentile 全 null(Service 兜底)
 */
public class RankInMajorVO {

    private String     studentId;
    private String     name;
    private Integer    majorId;
    private String     majorName;
    private BigDecimal myGpa;
    private Integer    rank;
    private Long       totalInMajor;
    private BigDecimal percentile;

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getMajorId() { return majorId; }
    public void setMajorId(Integer majorId) { this.majorId = majorId; }

    public String getMajorName() { return majorName; }
    public void setMajorName(String majorName) { this.majorName = majorName; }

    public BigDecimal getMyGpa() { return myGpa; }
    public void setMyGpa(BigDecimal myGpa) { this.myGpa = myGpa; }

    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }

    public Long getTotalInMajor() { return totalInMajor; }
    public void setTotalInMajor(Long totalInMajor) { this.totalInMajor = totalInMajor; }

    public BigDecimal getPercentile() { return percentile; }
    public void setPercentile(BigDecimal percentile) { this.percentile = percentile; }
}
