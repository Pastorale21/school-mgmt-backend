package com.school.mgmt.dto.response;

import java.time.LocalDateTime;

/**
 * 当前登录用户信息。lastLoginAt 通过全局 JacksonConfig 序列化为 "yyyy-MM-dd HH:mm:ss"。
 */
public class UserInfoResponse {

    private Integer userId;
    private String username;
    private String role;
    private String name;
    private String refId;
    private String email;
    private String phone;
    private LocalDateTime lastLoginAt;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}
