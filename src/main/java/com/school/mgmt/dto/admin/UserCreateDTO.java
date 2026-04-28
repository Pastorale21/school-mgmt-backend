package com.school.mgmt.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * adm-U3 新建用户。前端嵌套 profile;后端按 role 分支校验。
 *
 * password 只校验长度 6-32,不做强度校验(决策 A1)。BCrypt 编码在 Service 完成。
 */
public class UserCreateDTO {

    @NotBlank(message = "username 不能为空")
    @Size(min = 3, max = 32, message = "username 长度 3-32")
    private String username;

    @NotBlank(message = "password 不能为空")
    @Size(min = 6, max = 32, message = "password 长度 6-32")
    private String password;

    @NotBlank(message = "role 不能为空")
    @Pattern(regexp = "^(admin|teacher|student)$", message = "role 必须是 admin/teacher/student")
    private String role;

    @Size(max = 64, message = "email 长度不能超过 64")
    private String email;

    @Size(max = 20, message = "phone 长度不能超过 20")
    private String phone;

    @Valid
    private ProfileDTO profile;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public ProfileDTO getProfile() { return profile; }
    public void setProfile(ProfileDTO profile) { this.profile = profile; }
}
