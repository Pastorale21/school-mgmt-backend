package com.school.mgmt.dto.admin;

import java.math.BigDecimal;

/**
 * 专业列表项 / 详情共用 VO。
 * deptName 来自 JOIN department,studentCount 来自相关子查询(student.major_id)。
 */
public class MajorVO {

    private Integer    majorId;
    private Integer    deptId;
    private String     deptName;
    private String     majorName;
    private BigDecimal totalCredits;
    private Integer    studentCount;

    public Integer getMajorId() { return majorId; }
    public void setMajorId(Integer majorId) { this.majorId = majorId; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public String getMajorName() { return majorName; }
    public void setMajorName(String majorName) { this.majorName = majorName; }

    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal totalCredits) { this.totalCredits = totalCredits; }

    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
}
