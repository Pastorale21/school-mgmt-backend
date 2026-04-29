package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * adm-S5 切换学期阶段。
 *   phase 必填,取值 ∈ ENUM
 *   force 可空(默认 false):严格状态机迁移;true 时跳过,allow 任意切换
 *
 * 决策 B:严格状态机
 *   not_started → enrolling → teaching → grading → finished
 *   严格模式只允许"前进一步";force=true 是给 admin 的逃生口。
 */
public class SemesterPhaseUpdateDTO {

    @NotBlank(message = "phase 不能为空")
    @Pattern(regexp = "^(not_started|enrolling|teaching|grading|finished)$",
             message = "phase 取值非法")
    private String phase;

    /** 默认 false。Boolean 包装类,Jackson 缺字段时反序列化为 null,Service 把 null 视作 false。 */
    private Boolean force;

    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }

    public Boolean getForce() { return force; }
    public void setForce(Boolean force) { this.force = force; }
}
