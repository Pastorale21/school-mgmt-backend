package com.school.mgmt.interceptor;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.constant.RedisKeys;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 拦截器。preHandle 顺序:
 *   1. 取 Authorization 头 → 没值或前缀不对 → 1002 TOKEN_INVALID
 *   2. Redis 黑名单命中 → 1002 TOKEN_INVALID(等同失效)
 *   3. JwtUtil.parse:
 *        - ExpiredJwtException → 1003 TOKEN_EXPIRED
 *        - 其他 JwtException → 1002 TOKEN_INVALID
 *   4. 解析成功 → UserContext.set(userId, role) 写入当前线程
 *
 * afterCompletion 必须 UserContext.clear(),Tomcat 线程是复用的,不清会把上一个用户身份带到下一个请求。
 *
 * 黑名单 key 格式:jwt:blacklist:<token>(与 logout 接口约定一致)
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redis;

    @Value("${jwt.header}")
    private String headerName;

    @Value("${jwt.prefix}")
    private String tokenPrefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader(headerName);
        if (header == null || !header.startsWith(tokenPrefix)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        String token = header.substring(tokenPrefix.length()).trim();
        if (token.isEmpty()) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        Boolean blacklisted = redis.hasKey(RedisKeys.JWT_BLACKLIST_PREFIX + token);
        if (Boolean.TRUE.equals(blacklisted)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        Claims claims;
        try {
            claims = jwtUtil.parse(token);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ResultCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        Integer userId = Integer.valueOf(claims.getSubject());
        String role = claims.get("role", String.class);
        UserContext.set(userId, role);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
