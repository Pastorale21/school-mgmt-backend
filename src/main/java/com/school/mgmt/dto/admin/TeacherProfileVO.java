package com.school.mgmt.dto.admin;

public class TeacherProfileVO {

    private String  teacherId;
    private String  name;
    private Integer deptId;
    private String  deptName;
    private String  title;

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
