package com.school.mgmt.constant;

/**
 * Redis key 前缀集中管理。所有模块拼 Redis key 时统一引用本类常量,
 * 不要在业务代码里硬编码字符串字面量,避免多处不一致。
 */
public final class RedisKeys {

    private RedisKeys() {
    }

    /** JWT 黑名单 key 前缀(logout 后 token 进黑名单时用) */
    public static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";

    // 后面其他模块的 Redis key 前缀也加在这里,集中管理
}
