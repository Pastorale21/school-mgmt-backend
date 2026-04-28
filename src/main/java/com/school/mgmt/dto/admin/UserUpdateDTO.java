package com.school.mgmt.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

/**
 * adm-U4 修改用户。所有字段可空(部分更新)。
 *
 * 决策 D:不允许改 username / role / status / password —— 即使前端传了也忽略,
 * 这些字段不在本 DTO 里就不能被反序列化。学号/工号在 ProfileDTO 里有 setter,
 * Service 端在 update 流程**主动忽略** student_id / teacher_id 字段。
 */
public class UserUpdateDTO {

    @Size(max = 64, message = "email 长度不能超过 64")
    private String email;

    @Size(max = 20, message = "phone 长度不能超过 20")
    private String phone;

    @Valid
    private ProfileDTO profile;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public ProfileDTO getProfile() { return profile; }
    public void setProfile(ProfileDTO profile) { this.profile = profile; }
}
