package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.constant.RedisKeys;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.request.ChangePasswordRequest;
import com.school.mgmt.dto.request.LoginRequest;
import com.school.mgmt.dto.response.LoginResponse;
import com.school.mgmt.dto.response.UserInfoResponse;
import com.school.mgmt.entity.Student;
import com.school.mgmt.entity.Teacher;
import com.school.mgmt.entity.User;
import com.school.mgmt.mapper.StudentMapper;
import com.school.mgmt.mapper.TeacherMapper;
import com.school.mgmt.mapper.UserMapper;
import com.school.mgmt.service.AuthService;
import com.school.mgmt.util.JwtUtil;
import com.school.mgmt.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现。
 *
 * 维护的冗余字段:
 *   - user.last_login_at  登录成功后更新(失败不影响登录)
 *
 * 错误码使用:
 *   1001 LOGIN_FAILED         用户名不存在 / 密码错(共用,防用户名枚举)
 *   1002 TOKEN_INVALID        UserContext 取不到 userId(理论不可能,兜底)
 *   1005 ACCOUNT_DISABLED     user.status != 1
 *   1006 OLD_PASSWORD_WRONG   修改密码时旧密码不匹配
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redis;

    @Value("${jwt.expire-minutes}")
    private long expireMinutes;

    @Override
    public LoginResponse login(LoginRequest req) {
        User user = userMapper.findByUsername(req.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        if (!PasswordUtil.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        NameRef nr = resolveNameAndRef(user);
        String token = jwtUtil.generate(user.getUserId(), user.getRole());

        // last_login_at 更新失败不影响登录,吞掉异常仅打 warn
        try {
            userMapper.updateLastLoginAt(user.getUserId(), LocalDateTime.now());
        } catch (Exception e) {
            log.warn("更新 last_login_at 失败,不影响登录: userId={}", user.getUserId(), e);
        }

        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setExpiresIn((int) (expireMinutes * 60L));
        resp.setUserId(user.getUserId());
        resp.setUsername(user.getUsername());
        resp.setRole(user.getRole());
        resp.setName(nr.name);
        resp.setRefId(nr.refId);
        return resp;
    }

    @Override
    public void logout(String token) {
        long remaining = jwtUtil.getRemainingSeconds(token);
        if (remaining > 0) {
            redis.opsForValue().set(
                    RedisKeys.JWT_BLACKLIST_PREFIX + token,
                    "1",
                    remaining,
                    TimeUnit.SECONDS
            );
        }
        // afterCompletion 也会清,这里显式 clear 让意图明确
        UserContext.clear();
    }

    @Override
    public UserInfoResponse getCurrentUserInfo() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }

        NameRef nr = resolveNameAndRef(user);

        UserInfoResponse resp = new UserInfoResponse();
        resp.setUserId(user.getUserId());
        resp.setUsername(user.getUsername());
        resp.setRole(user.getRole());
        resp.setName(nr.name);
        resp.setRefId(nr.refId);
        resp.setEmail(user.getEmail());
        resp.setPhone(user.getPhone());
        resp.setLastLoginAt(user.getLastLoginAt());
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordRequest req, String token) {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        if (!PasswordUtil.matches(req.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_WRONG);
        }

        String newHash = PasswordUtil.encode(req.getNewPassword());
        userMapper.updatePassword(userId, newHash);

        // 当前 token 进黑名单,强制用户用新密码重登
        long remaining = jwtUtil.getRemainingSeconds(token);
        if (remaining > 0) {
            redis.opsForValue().set(
                    RedisKeys.JWT_BLACKLIST_PREFIX + token,
                    "1",
                    remaining,
                    TimeUnit.SECONDS
            );
        }
    }

    /**
     * 按 role 查 (姓名, ref_id):
     *   student → (student.name, student_id)
     *   teacher → (teacher.name, teacher_id)
     *   admin   → (username, null)
     * 数据缺失视为系统错误(FK 应当保证存在)。
     */
    private NameRef resolveNameAndRef(User user) {
        String role = user.getRole();
        if ("student".equals(role)) {
            Student s = studentMapper.findByUserId(user.getUserId());
            if (s == null) throw new BusinessException(ResultCode.SYSTEM_ERROR);
            return new NameRef(s.getName(), s.getStudentId());
        } else if ("teacher".equals(role)) {
            Teacher t = teacherMapper.findByUserId(user.getUserId());
            if (t == null) throw new BusinessException(ResultCode.SYSTEM_ERROR);
            return new NameRef(t.getName(), t.getTeacherId());
        } else if ("admin".equals(role)) {
            return new NameRef(user.getUsername(), null);
        } else {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
    }

    private static final class NameRef {
        final String name;
        final String refId;
        NameRef(String name, String refId) {
            this.name = name;
            this.refId = refId;
        }
    }
}
