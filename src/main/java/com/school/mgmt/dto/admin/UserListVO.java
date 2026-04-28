package com.school.mgmt.dto.admin;

import java.time.LocalDateTime;

/**
 * adm-U1 列表项。LEFT JOIN student/teacher 拿:
 *   name   = COALESCE(student.name, teacher.name)
 *   refId  = COALESCE(student.student_id, teacher.teacher_id)
 * admin 角色没有这两个字段(profile 表无对应行),为 null —— 全局 NON_NULL 输出会省掉。
 */
public class UserListVO {

    private Integer       userId;
    private String        username;
    private String        role;
    private String        email;
    private String        phone;
    private Integer       status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private String        name;
    private String        refId;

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

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }
}
