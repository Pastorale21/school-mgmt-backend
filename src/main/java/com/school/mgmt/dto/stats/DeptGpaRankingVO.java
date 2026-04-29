package com.school.mgmt.dto.stats;

import java.math.BigDecimal;

/**
 * stat-A4 院系 GPA 排名单条。仅含至少 1 名学生的院系。
 */
public class DeptGpaRankingVO {

    private Integer    deptId;
    private String     deptName;
    private Long       studentCount;
    private BigDecimal avgGpa;
    private BigDecimal maxGpa;
    private BigDecimal minGpa;

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public Long getStudentCount() { return studentCount; }
    public void setStudentCount(Long studentCount) { this.studentCount = studentCount; }

    public BigDecimal getAvgGpa() { return avgGpa; }
    public void setAvgGpa(BigDecimal avgGpa) { this.avgGpa = avgGpa; }

    public BigDecimal getMaxGpa() { return maxGpa; }
    public void setMaxGpa(BigDecimal maxGpa) { this.maxGpa = maxGpa; }

    public BigDecimal getMinGpa() { return minGpa; }
    public void setMinGpa(BigDecimal minGpa) { this.minGpa = minGpa; }
}
