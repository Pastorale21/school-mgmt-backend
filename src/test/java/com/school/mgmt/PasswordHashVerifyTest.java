package com.school.mgmt;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希校验工具测试。
 *
 * 用途:验证 sql/02_init_data.sql 里的 BCrypt 哈希值是否跟预期密码匹配。
 * 当怀疑初始数据密码对不上时跑这个,可以快速排查是数据问题还是代码问题。
 *
 * 不是 CI 测试,手动跑。
 */
class PasswordHashVerifyTest {

    @Test
    void checkAdminHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        boolean ok = encoder.matches(
                "Admin@123",
                "$2b$10$Q5u/iL3ZqOAt8XU.Dn1LTexGW6IH.ueJRGhEj5iRIGAdTCbVshkDK"
        );
        System.out.println("BCRYPT_MATCH_RESULT=" + ok);
    }
}
