package com.school.mgmt.dto.admin;

/**
 * 院系列表项 / 详情共用 VO。Java 字段驼峰,JSON 经全局 SnakeCase 策略输出 snake_case。
 *
 * 统计字段(majorCount / teacherCount / courseCount)由相关子查询拿到,
 * 不是 LEFT JOIN GROUP BY —— 院系数量小、字段直观、避免行膨胀。
 */
public class DeptVO {

    private Integer deptId;
    private String  deptName;
    private Integer majorCount;
    private Integer teacherCount;
    private Integer courseCount;

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public Integer getMajorCount() { return majorCount; }
    public void setMajorCount(Integer majorCount) { this.majorCount = majorCount; }

    public Integer getTeacherCount() { return teacherCount; }
    public void setTeacherCount(Integer teacherCount) { this.teacherCount = teacherCount; }

    public Integer getCourseCount() { return courseCount; }
    public void setCourseCount(Integer courseCount) { this.courseCount = courseCount; }
}
