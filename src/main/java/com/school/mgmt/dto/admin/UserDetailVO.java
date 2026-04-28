package com.school.mgmt.dto.admin;

import java.time.LocalDateTime;

/**
 * adm-U2 详情。基础字段 + 按 role 嵌套 profile。
 *   role=student  → studentProfile 非空,teacherProfile 为 null
 *   role=teacher  → 反之
 *   role=admin    → 两个都为 null(全局 NON_NULL 输出会省掉)
 */
public class UserDetailVO {

    private Integer       userId;
    private String        username;
    private String        role;
    private String        email;
    private String        phone;
    private Integer       status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;

    private StudentProfileVO studentProfile;
    private TeacherProfileVO teacherProfile;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public StudentProfileVO getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfileVO studentProfile) { this.studentProfile = studentProfile; }

    public TeacherProfileVO getTeacherProfile() { return teacherProfile; }
    public void setTeacherProfile(TeacherProfileVO teacherProfile) { this.teacherProfile = teacherProfile; }
}
