package com.school.mgmt.dto.response;

/**
 * 登录响应。Java 字段小驼峰,通过全局 Jackson SnakeCase 策略自动序列化为
 *   token / expires_in / user_id / username / role / name / ref_id
 *
 * admin 角色 refId = null,被 Jackson NON_NULL 策略剔除,JSON 中不出现 ref_id 字段。
 */
public class LoginResponse {

    private String token;
    private Integer expiresIn;
    private Integer userId;
    private String username;
    private String role;
    private String name;
    private String refId;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Integer getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Integer expiresIn) { this.expiresIn = expiresIn; }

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
}
