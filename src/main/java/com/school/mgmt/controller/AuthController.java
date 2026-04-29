package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.dto.request.ChangePasswordRequest;
import com.school.mgmt.dto.request.LoginRequest;
import com.school.mgmt.dto.response.LoginResponse;
import com.school.mgmt.dto.response.UserInfoResponse;
import com.school.mgmt.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * auth
 *
 * <p>认证模块,提供登录 / 登出 / 获取当前用户 / 修改密码,4 接口。
 * 登录成功后签发 JWT,客户端后续请求需带 Authorization: Bearer {token}。
 *
 * <p><b>权限要求:</b>登录公开;其他需已登录用户
 * <p><b>错误码段:</b>1001-1007(认证段)
 *
 * @author school-mgmt
 * @since Step 1+2
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Value("${jwt.prefix}")
    private String tokenPrefix;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String authHeader) {
        authService.logout(stripPrefix(authHeader));
        return Result.ok();
    }

    @GetMapping("/me")
    public Result<UserInfoResponse> me() {
        return Result.ok(authService.getCurrentUserInfo());
    }

    @PutMapping("/password")
    public Result<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest req,
            @RequestHeader("Authorization") String authHeader) {
        authService.changePassword(req, stripPrefix(authHeader));
        return Result.ok();
    }

    /** 截掉 "Bearer " 前缀拿纯 token。走到这里 JwtInterceptor 已经验过格式。 */
    private String stripPrefix(String authHeader) {
        return authHeader.substring(tokenPrefix.length()).trim();
    }
}
