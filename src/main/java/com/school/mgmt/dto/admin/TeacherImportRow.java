package com.school.mgmt.dto.admin;

import com.alibaba.excel.annotation.ExcelProperty;

public class TeacherImportRow {

    @ExcelProperty("username")   private String  username;
    @ExcelProperty("password")   private String  password;
    @ExcelProperty("teacher_id") private String  teacherId;
    @ExcelProperty("name")       private String  name;
    @ExcelProperty("dept_id")    private Integer deptId;
    @ExcelProperty("title")      private String  title;
    @ExcelProperty("email")      private String  email;
    @ExcelProperty("phone")      private String  phone;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
