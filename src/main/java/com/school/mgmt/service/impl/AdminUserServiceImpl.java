package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.admin.ProfileDTO;
import com.school.mgmt.dto.admin.StudentProfileVO;
import com.school.mgmt.dto.admin.TeacherProfileVO;
import com.school.mgmt.dto.admin.UserCreateDTO;
import com.school.mgmt.dto.admin.UserDetailVO;
import com.school.mgmt.dto.admin.UserListVO;
import com.school.mgmt.dto.admin.UserUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.entity.Student;
import com.school.mgmt.entity.Teacher;
import com.school.mgmt.entity.User;
import com.school.mgmt.mapper.AdminUserMapper;
import com.school.mgmt.service.AdminUserService;
import com.school.mgmt.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * adm-U1 ~ U6。
 *
 * 决策落地:
 *   D:U4 不允许改 username / role / status / password / 学号工号 —— DTO 没暴露 + Service 不读
 *   E:U5 停用自己 → 2003
 *   C2:U5 停用不动 Redis 黑名单,旧 token 自然过期
 *   B1:U6 重置为固定 Reset@123
 *
 * 校验顺序在 create / update 里固定为:
 *   1) 字段格式(@Valid 已做)
 *   2) 唯一性(username / 学号工号)
 *   3) 外键有效性(major / dept 存在)
 *   4) 写数据库
 */
@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final String RESET_PASSWORD_DEFAULT = "Reset@123";

    @Autowired
    private AdminUserMapper mapper;

    @Override
    public PageResponse<UserListVO> list(String role, String keyword, Integer status,
                                         Integer page, Integer pageSize) {
        int p  = (page == null || page < 1) ? 1 : page;
        int ps = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        if (ps > 100) ps = 100;

        String r = blankToNull(role);
        String k = blankToNull(keyword);

        long total = mapper.countList(r, status, k);
        if (total == 0) {
            return PageResponse.of(0L, p, ps, Collections.emptyList());
        }
        int offset = (p - 1) * ps;
        List<UserListVO> list = mapper.findList(r, status, k, offset, ps);
        return PageResponse.of(total, p, ps, list);
    }

    @Override
    public UserDetailVO detail(Integer userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        User user = mapper.findUserById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        UserDetailVO vo = new UserDetailVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        vo.setLastLoginAt(user.getLastLoginAt());
        vo.setCreatedAt(user.getCreatedAt());

        if ("student".equals(user.getRole())) {
            StudentProfileVO sp = mapper.findStudentProfileByUserId(userId);
            vo.setStudentProfile(sp);
        } else if ("teacher".equals(user.getRole())) {
            TeacherProfileVO tp = mapper.findTeacherProfileByUserId(userId);
            vo.setTeacherProfile(tp);
        }
        return vo;
    }

    @Override
    @Transactional
    public Integer create(UserCreateDTO dto) {
        if (mapper.countByUsername(dto.getUsername()) > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }
        String role = dto.getRole();
        ProfileDTO profile = dto.getProfile();

        // 按 role 分支校验 profile + 外键
        if ("student".equals(role)) {
            requireStudentProfile(profile);
            if (mapper.countByStudentId(profile.getStudentId()) > 0) {
                throw new BusinessException(ResultCode.REF_ID_EXISTS);
            }
            if (mapper.countMajor(profile.getMajorId()) == 0) {
                throw new BusinessException(ResultCode.PARAM_INVALID, "专业不存在");
            }
        } else if ("teacher".equals(role)) {
            requireTeacherProfile(profile);
            if (mapper.countByTeacherId(profile.getTeacherId()) > 0) {
                throw new BusinessException(ResultCode.REF_ID_EXISTS);
            }
            if (mapper.countDept(profile.getDeptId()) == 0) {
                throw new BusinessException(ResultCode.PARAM_INVALID, "院系不存在");
            }
        }
        // role=admin 不需要 profile,即使前端传了也忽略

        // 写 user 表(useGeneratedKeys 把 userId 回填到 user 实体)
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(PasswordUtil.encode(dto.getPassword()));
        user.setRole(role);
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        mapper.insertUser(user);
        Integer userId = user.getUserId();

        // 按 role 写 profile
        if ("student".equals(role)) {
            Student s = new Student();
            s.setStudentId(profile.getStudentId());
            s.setUserId(userId);
            s.setMajorId(profile.getMajorId());
            s.setName(profile.getName());
            s.setGender(profile.getGender());
            s.setEnrollYear(profile.getEnrollYear());
            s.setClassName(profile.getClassName());
            s.setTotalCredits(BigDecimal.ZERO);
            s.setGpa(BigDecimal.ZERO);
            mapper.insertStudent(s);
        } else if ("teacher".equals(role)) {
            Teacher t = new Teacher();
            t.setTeacherId(profile.getTeacherId());
            t.setUserId(userId);
            t.setDeptId(profile.getDeptId());
            t.setName(profile.getName());
            t.setTitle(profile.getTitle());
            mapper.insertTeacher(t);
        }
        return userId;
    }

    @Override
    @Transactional
    public void update(Integer userId, UserUpdateDTO dto) {
        if (userId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        User user = mapper.findUserById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // user 表:email / phone 至少一个非 null 才执行 UPDATE(避免空 SET 子句)
        if (dto.getEmail() != null || dto.getPhone() != null) {
            mapper.updateUserEmailPhone(userId, dto.getEmail(), dto.getPhone());
        }

        // profile 部分更新,按当前 user.role 分支
        ProfileDTO p = dto.getProfile();
        if (p == null) return;

        if ("student".equals(user.getRole())) {
            // 校验 majorId(若传了)
            if (p.getMajorId() != null && mapper.countMajor(p.getMajorId()) == 0) {
                throw new BusinessException(ResultCode.PARAM_INVALID, "专业不存在");
            }
            // 至少一个 profile 字段非 null 才执行
            if (anyNonNull(p.getName(), p.getGender(), p.getEnrollYear(),
                           p.getMajorId(), p.getClassName())) {
                mapper.updateStudentProfile(userId,
                        p.getName(), p.getGender(), p.getEnrollYear(),
                        p.getMajorId(), p.getClassName());
            }
        } else if ("teacher".equals(user.getRole())) {
            if (p.getDeptId() != null && mapper.countDept(p.getDeptId()) == 0) {
                throw new BusinessException(ResultCode.PARAM_INVALID, "院系不存在");
            }
            if (anyNonNull(p.getName(), p.getDeptId(), p.getTitle())) {
                mapper.updateTeacherProfile(userId, p.getName(), p.getDeptId(), p.getTitle());
            }
        }
        // admin 角色:profile 字段被忽略
    }

    @Override
    @Transactional
    public void updateStatus(Integer userId, Integer status) {
        if (userId == null || status == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        // 决策 E:停用自己拒绝
        Integer currentUserId = UserContext.getUserId();
        if (status == 0 && Objects.equals(currentUserId, userId)) {
            throw new BusinessException(ResultCode.CANNOT_DEACTIVATE_SELF);
        }
        if (mapper.findUserById(userId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        mapper.updateStatus(userId, status);
    }

    @Override
    @Transactional
    public String resetPassword(Integer userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findUserById(userId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        mapper.updatePasswordHash(userId, PasswordUtil.encode(RESET_PASSWORD_DEFAULT));
        return RESET_PASSWORD_DEFAULT;
    }

    // ---- helpers ----

    private static void requireStudentProfile(ProfileDTO p) {
        if (p == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "student profile 缺失");
        }
        requireNonBlank(p.getStudentId(), "student_id");
        requireNonBlank(p.getName(), "name");
        requireNonBlank(p.getGender(), "gender");
        requireNonNull(p.getEnrollYear(), "enroll_year");
        requireNonNull(p.getMajorId(), "major_id");
        requireNonBlank(p.getClassName(), "class_name");
    }

    private static void requireTeacherProfile(ProfileDTO p) {
        if (p == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "teacher profile 缺失");
        }
        requireNonBlank(p.getTeacherId(), "teacher_id");
        requireNonBlank(p.getName(), "name");
        requireNonNull(p.getDeptId(), "dept_id");
        requireNonBlank(p.getTitle(), "title");
    }

    private static void requireNonBlank(String s, String field) {
        if (s == null || s.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "profile." + field + " 不能为空");
        }
    }

    private static void requireNonNull(Object o, String field) {
        if (o == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "profile." + field + " 不能为空");
        }
    }

    private static boolean anyNonNull(Object... xs) {
        for (Object x : xs) if (x != null) return true;
        return false;
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
