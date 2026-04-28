package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * adm-U3 / adm-U4 嵌套 profile。字段是 student + teacher 两套字段的并集。
 * Service 按 role 分支:
 *   role=student  → 必填 studentId / name / gender / enrollYear / majorId / className
 *   role=teacher  → 必填 teacherId / name / deptId / title
 *   role=admin    → 整段可省略
 *
 * 字段级注解只做基础格式校验(长度、正则);"必填"由 Service 按 role 分支判 null。
 * 这样比用 polymorphic Jackson 反序列化简单可靠 —— 同一份 JSON 适配两种 role,前端 schema 一致。
 */
public class ProfileDTO {

    // ---- student 字段 ----
    @Size(max = 20, message = "student_id 长度不能超过 20")
    private String studentId;

    @Pattern(regexp = "^[MF]$", message = "gender 必须是 M 或 F")
    private String gender;

    private Integer enrollYear;

    private Integer majorId;

    @Size(max = 32, message = "class_name 长度不能超过 32")
    private String className;

    // ---- teacher 字段 ----
    @Size(max = 20, message = "teacher_id 长度不能超过 20")
    private String teacherId;

    private Integer deptId;

    @Size(max = 32, message = "title 长度不能超过 32")
    private String title;

    // ---- 共用字段 ----
    @Size(max = 32, message = "name 长度不能超过 32")
    private String name;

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

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
