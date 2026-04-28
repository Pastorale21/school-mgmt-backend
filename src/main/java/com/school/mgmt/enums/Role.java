package com.school.mgmt.enums;

/**
 * 用户角色。code 与 user 表 ENUM('admin','teacher','student') 一一对应。
 *
 * 用途:@RequiresRole 注解的参数类型,以及切面里用 fromCode 把 UserContext 中的字符串
 * 转成强类型枚举做比对。纯数据,不挂业务方法。
 */
public enum Role {

    ADMIN("admin"),
    TEACHER("teacher"),
    STUDENT("student");

    private final String code;

    Role(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * 数据库字符串 → 枚举。匹配不到返回 null,不抛异常 —— 调用方自己判 null,
     * 让上层(切面)用业务异常给出明确错误码,避免在这里就把控制流劫持掉。
     */
    public static Role fromCode(String code) {
        if (code == null) return null;
        for (Role r : values()) {
            if (r.code.equals(code)) return r;
        }
        return null;
    }
}
