package com.school.mgmt.dto.admin;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * adm-U7 student 角色 Excel 行模型。@ExcelProperty 标头名,EasyExcel 按列名匹配。
 *
 * email / phone 可空,其他字段在 Service 层校验必填。EasyExcel 不会做必填校验。
 */
public class StudentImportRow {

    @ExcelProperty("username")    private String  username;
    @ExcelProperty("password")    private String  password;
    @ExcelProperty("student_id")  private String  studentId;
    @ExcelProperty("name")        private String  name;
    @ExcelProperty("gender")      private String  gender;
    @ExcelProperty("enroll_year") private Integer enrollYear;
    @ExcelProperty("major_id")    private Integer majorId;
    @ExcelProperty("class_name")  private String  className;
    @ExcelProperty("email")       private String  email;
    @ExcelProperty("phone")       private String  phone;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Integer getEnrollYear() { return enrollYear; }
    public void setEnrollYear(Integer enrollYear) { this.enrollYear = enrollYear; }

    public Integer getMajorId() { return majorId; }
    public void setMajorId(Integer majorId) { this.majorId = majorId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
