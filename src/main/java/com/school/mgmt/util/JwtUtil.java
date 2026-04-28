package com.school.mgmt.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具(jjwt 0.12.x API)。
 *
 * 约定:
 *   subject = userId(字符串形式)
 *   自定义 claim "role" = 用户角色(admin / teacher / student)
 *   有效期由 application.yml 的 jwt.expire-minutes 决定
 *
 * 0.12.x 与 0.11.x 的差异:
 *   - parserBuilder() 已废弃,改用 Jwts.parser().verifyWith(key).build()
 *   - signWith(key, alg) 改成 signWith(key)(算法由 key 类型推断)
 *   - claim 取值用 .getPayload()(原 .getBody())
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-minutes}")
    private long expireMinutes;

    private SecretKey key;

    @PostConstruct
    private void init() {
        // HS256 要求 key >= 256 bit(32 字节)。直接拿 UTF-8 字节,长度不够会抛异常,提示开发者把密钥改长。
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 签发 token */
    public String generate(Integer userId, String role) {
        long nowMs = System.currentTimeMillis();
        Date now = new Date(nowMs);
        Date exp = new Date(nowMs + expireMinutes * 60_000L);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .issuedAt(now)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    /**
     * 解析 token。
     * 签名错 → SignatureException;格式错 → MalformedJwtException;过期 → ExpiredJwtException。
     * 这些异常都是 JwtException 的子类,由调用方(JwtInterceptor)分流处理。
     */
    public Claims parse(String token) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
        return jws.getPayload();
    }

    /**
     * 拿 token 剩余有效期(秒)。给 logout 用:把 token 进 Redis 黑名单时设 TTL,过期自动清理。
     * 已过期或拿不到 exp 时返回 0。
     */
    public long getRemainingSeconds(String token) {
        try {
            Claims claims = parse(token);
            Date exp = claims.getExpiration();
            if (exp == null) return 0;
            long remaining = (exp.getTime() - System.currentTimeMillis()) / 1000L;
            return Math.max(remaining, 0);
        } catch (Exception e) {
            return 0;
        }
    }
}
