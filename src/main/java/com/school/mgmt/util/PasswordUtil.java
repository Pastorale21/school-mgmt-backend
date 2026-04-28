package com.school.mgmt.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具。封装 BCrypt 哈希与校验,cost=10(默认),与 sql/02_init_data.sql 中初始哈希匹配。
 *
 * 不要换 cost、不要换算法 —— 改了之后老的哈希全部对不上。
 */
public final class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordUtil() {
    }

    public static String encode(String raw) {
        return ENCODER.encode(raw);
    }

    public static boolean matches(String raw, String hashed) {
        return ENCODER.matches(raw, hashed);
    }
}
