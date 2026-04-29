package com.school.mgmt.service.impl;

import com.alibaba.excel.EasyExcel;
import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.admin.ImportFailItem;
import com.school.mgmt.dto.admin.ImportResultVO;
import com.school.mgmt.dto.admin.ProfileDTO;
import com.school.mgmt.dto.admin.StudentImportRow;
import com.school.mgmt.dto.admin.StudentProfileVO;
import com.school.mgmt.dto.admin.TeacherImportRow;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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

    private static final Logger log = LoggerFactory.getLogger(AdminUserServiceImpl.class);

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
            throwIfAny(validateStudentProfile(profile));
            if (mapper.countByStudentId(profile.getStudentId()) > 0) {
                throw new BusinessException(ResultCode.REF_ID_EXISTS);
            }
            if (mapper.countMajor(profile.getMajorId()) == 0) {
                throw new BusinessException(ResultCode.PARAM_INVALID, "专业不存在");
            }
        } else if ("teacher".equals(role)) {
            throwIfAny(validateTeacherProfile(profile));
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

    // ---- 字段校验:返回错误 msg 列表(空=OK)----
    // adm-U3 / adm-U7 共用,所以做成 String 返回式而不是直接抛异常。

    static List<String> validateStudentProfile(ProfileDTO p) {
        List<String> errs = new ArrayList<>();
        if (p == null) {
            errs.add("profile 缺失");
            return errs;
        }
        requireNonBlank(errs, p.getStudentId(), "student_id");
        requireNonBlank(errs, p.getName(), "name");
        requireNonBlank(errs, p.getGender(), "gender");
        requireNonNull(errs, p.getEnrollYear(), "enroll_year");
        requireNonNull(errs, p.getMajorId(), "major_id");
        requireNonBlank(errs, p.getClassName(), "class_name");
        return errs;
    }

    static List<String> validateTeacherProfile(ProfileDTO p) {
        List<String> errs = new ArrayList<>();
        if (p == null) {
            errs.add("profile 缺失");
            return errs;
        }
        requireNonBlank(errs, p.getTeacherId(), "teacher_id");
        requireNonBlank(errs, p.getName(), "name");
        requireNonNull(errs, p.getDeptId(), "dept_id");
        requireNonBlank(errs, p.getTitle(), "title");
        return errs;
    }

    private static void requireNonBlank(List<String> errs, String s, String field) {
        if (s == null || s.isBlank()) {
            errs.add("profile." + field + " 不能为空");
        }
    }

    private static void requireNonNull(List<String> errs, Object o, String field) {
        if (o == null) {
            errs.add("profile." + field + " 不能为空");
        }
    }

    /** adm-U3 用:校验列表非空则抛第一条(保留原"早抛"语义,前端拿单条 msg)。 */
    private static void throwIfAny(List<String> errs) {
        if (!errs.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, errs.get(0));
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

    // ===== adm-U7 批量导入 =====

    @Override
    public ImportResultVO importUsers(String role, MultipartFile file) {
        // 整文件级校验(不开事务,直接抛 9001)
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "文件为空");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "文件类型错误,仅支持 .xlsx");
        }
        if (role == null || role.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "role 不能为空");
        }

        if ("student".equals(role)) {
            return importStudents(file);
        } else if ("teacher".equals(role)) {
            return importTeachers(file);
        } else {
            throw new BusinessException(ResultCode.PARAM_INVALID,
                    "role 只支持 student / teacher,本批不支持 admin 批量导入");
        }
    }

    /**
     * 决策 Y3:先全量校验、收集 fails;有任一错则整批不写;全过则一个事务批量 INSERT。
     * 不在 importStudents 上加 @Transactional —— 校验阶段不需要事务,真正写库的逻辑在
     * batchPersistStudents 上加 @Transactional。
     */
    private ImportResultVO importStudents(MultipartFile file) {
        List<StudentImportRow> rows = parseExcel(file, StudentImportRow.class);
        if (rows.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "Excel 内容为空");
        }

        List<ImportFailItem> fails = new ArrayList<>();

        // 1) 字段格式 + 必填(逐行)
        for (int i = 0; i < rows.size(); i++) {
            StudentImportRow r = rows.get(i);
            int rowIndex = i + 2; // Excel 行号:表头第 1 行,数据从第 2 行
            if (isBlank(r.getUsername())) fails.add(new ImportFailItem(rowIndex, "username 必填"));
            if (isBlank(r.getPassword())) fails.add(new ImportFailItem(rowIndex, "password 必填"));
            if (r.getPassword() != null && (r.getPassword().length() < 6 || r.getPassword().length() > 32)) {
                fails.add(new ImportFailItem(rowIndex, "password 长度 6-32"));
            }
            for (String e : validateStudentProfile(toProfile(r))) {
                fails.add(new ImportFailItem(rowIndex, e));
            }
        }

        // 2) Excel 内部重复(只看格式合法的字段)
        Set<String> seenUsernames = new HashSet<>();
        Set<String> seenStudentIds = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            StudentImportRow r = rows.get(i);
            int rowIndex = i + 2;
            if (!isBlank(r.getUsername()) && !seenUsernames.add(r.getUsername())) {
                fails.add(new ImportFailItem(rowIndex, "Excel 内 username 重复:" + r.getUsername()));
            }
            if (!isBlank(r.getStudentId()) && !seenStudentIds.add(r.getStudentId())) {
                fails.add(new ImportFailItem(rowIndex, "Excel 内 student_id 重复:" + r.getStudentId()));
            }
        }

        // 3) 与 DB 冲突(批量 IN 查询)+ 4) FK 校验
        Set<String> dbUsernames = seenUsernames.isEmpty()
                ? Collections.emptySet()
                : new HashSet<>(mapper.selectExistingUsernames(seenUsernames));
        Set<String> dbStudentIds = seenStudentIds.isEmpty()
                ? Collections.emptySet()
                : new HashSet<>(mapper.selectExistingStudentIds(seenStudentIds));
        Set<Integer> seenMajorIds = rows.stream()
                .map(StudentImportRow::getMajorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Integer> dbMajorIds = seenMajorIds.isEmpty()
                ? Collections.emptySet()
                : new HashSet<>(mapper.selectExistingMajorIds(seenMajorIds));

        for (int i = 0; i < rows.size(); i++) {
            StudentImportRow r = rows.get(i);
            int rowIndex = i + 2;
            if (!isBlank(r.getUsername()) && dbUsernames.contains(r.getUsername())) {
                fails.add(new ImportFailItem(rowIndex, "username 已存在:" + r.getUsername()));
            }
            if (!isBlank(r.getStudentId()) && dbStudentIds.contains(r.getStudentId())) {
                fails.add(new ImportFailItem(rowIndex, "student_id 已存在:" + r.getStudentId()));
            }
            if (r.getMajorId() != null && !dbMajorIds.contains(r.getMajorId())) {
                fails.add(new ImportFailItem(rowIndex, "major_id 不存在:" + r.getMajorId()));
            }
        }

        if (!fails.isEmpty()) {
            fails.sort(Comparator.comparingInt(ImportFailItem::getRowIndex));
            return new ImportResultVO(0, fails.size(), fails);
        }

        // 全过 → 写库(独立事务方法)
        batchPersistStudents(rows);
        return new ImportResultVO(rows.size(), 0, Collections.emptyList());
    }

    private ImportResultVO importTeachers(MultipartFile file) {
        List<TeacherImportRow> rows = parseExcel(file, TeacherImportRow.class);
        if (rows.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "Excel 内容为空");
        }

        List<ImportFailItem> fails = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            TeacherImportRow r = rows.get(i);
            int rowIndex = i + 2;
            if (isBlank(r.getUsername())) fails.add(new ImportFailItem(rowIndex, "username 必填"));
            if (isBlank(r.getPassword())) fails.add(new ImportFailItem(rowIndex, "password 必填"));
            if (r.getPassword() != null && (r.getPassword().length() < 6 || r.getPassword().length() > 32)) {
                fails.add(new ImportFailItem(rowIndex, "password 长度 6-32"));
            }
            for (String e : validateTeacherProfile(toProfile(r))) {
                fails.add(new ImportFailItem(rowIndex, e));
            }
        }

        Set<String> seenUsernames = new HashSet<>();
        Set<String> seenTeacherIds = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            TeacherImportRow r = rows.get(i);
            int rowIndex = i + 2;
            if (!isBlank(r.getUsername()) && !seenUsernames.add(r.getUsername())) {
                fails.add(new ImportFailItem(rowIndex, "Excel 内 username 重复:" + r.getUsername()));
            }
            if (!isBlank(r.getTeacherId()) && !seenTeacherIds.add(r.getTeacherId())) {
                fails.add(new ImportFailItem(rowIndex, "Excel 内 teacher_id 重复:" + r.getTeacherId()));
            }
        }

        Set<String> dbUsernames = seenUsernames.isEmpty()
                ? Collections.emptySet()
                : new HashSet<>(mapper.selectExistingUsernames(seenUsernames));
        Set<String> dbTeacherIds = seenTeacherIds.isEmpty()
                ? Collections.emptySet()
                : new HashSet<>(mapper.selectExistingTeacherIds(seenTeacherIds));
        Set<Integer> seenDeptIds = rows.stream()
                .map(TeacherImportRow::getDeptId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Integer> dbDeptIds = seenDeptIds.isEmpty()
                ? Collections.emptySet()
                : new HashSet<>(mapper.selectExistingDeptIds(seenDeptIds));

        for (int i = 0; i < rows.size(); i++) {
            TeacherImportRow r = rows.get(i);
            int rowIndex = i + 2;
            if (!isBlank(r.getUsername()) && dbUsernames.contains(r.getUsername())) {
                fails.add(new ImportFailItem(rowIndex, "username 已存在:" + r.getUsername()));
            }
            if (!isBlank(r.getTeacherId()) && dbTeacherIds.contains(r.getTeacherId())) {
                fails.add(new ImportFailItem(rowIndex, "teacher_id 已存在:" + r.getTeacherId()));
            }
            if (r.getDeptId() != null && !dbDeptIds.contains(r.getDeptId())) {
                fails.add(new ImportFailItem(rowIndex, "dept_id 不存在:" + r.getDeptId()));
            }
        }

        if (!fails.isEmpty()) {
            fails.sort(Comparator.comparingInt(ImportFailItem::getRowIndex));
            return new ImportResultVO(0, fails.size(), fails);
        }

        batchPersistTeachers(rows);
        return new ImportResultVO(rows.size(), 0, Collections.emptyList());
    }

    @Transactional
    protected void batchPersistStudents(List<StudentImportRow> rows) {
        List<User> users = new ArrayList<>(rows.size());
        for (StudentImportRow r : rows) {
            User u = new User();
            u.setUsername(r.getUsername());
            u.setPasswordHash(PasswordUtil.encode(r.getPassword()));
            u.setRole("student");
            u.setEmail(r.getEmail());
            u.setPhone(r.getPhone());
            u.setStatus(1);
            users.add(u);
        }
        mapper.batchInsertUser(users);
        // 验证回填:每个 user_id 都应非 null(决策 U)
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId() == null) {
                throw new IllegalStateException(
                        "batchInsertUser 回填 user_id 失败 at index=" + i +
                        ",请检查 JDBC URL 是否带 rewriteBatchedStatements=true");
            }
        }
        log.info("adm-U7 student 批量插入 user 成功,count={},首尾 id={},{}",
                users.size(),
                users.get(0).getUserId(),
                users.get(users.size() - 1).getUserId());

        List<Student> students = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            StudentImportRow r = rows.get(i);
            Student s = new Student();
            s.setStudentId(r.getStudentId());
            s.setUserId(users.get(i).getUserId());
            s.setMajorId(r.getMajorId());
            s.setName(r.getName());
            s.setGender(r.getGender());
            s.setEnrollYear(r.getEnrollYear());
            s.setClassName(r.getClassName());
            s.setTotalCredits(BigDecimal.ZERO);
            s.setGpa(BigDecimal.ZERO);
            students.add(s);
        }
        mapper.batchInsertStudent(students);
    }

    @Transactional
    protected void batchPersistTeachers(List<TeacherImportRow> rows) {
        List<User> users = new ArrayList<>(rows.size());
        for (TeacherImportRow r : rows) {
            User u = new User();
            u.setUsername(r.getUsername());
            u.setPasswordHash(PasswordUtil.encode(r.getPassword()));
            u.setRole("teacher");
            u.setEmail(r.getEmail());
            u.setPhone(r.getPhone());
            u.setStatus(1);
            users.add(u);
        }
        mapper.batchInsertUser(users);
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId() == null) {
                throw new IllegalStateException(
                        "batchInsertUser 回填 user_id 失败 at index=" + i);
            }
        }
        log.info("adm-U7 teacher 批量插入 user 成功,count={}", users.size());

        List<Teacher> teachers = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            TeacherImportRow r = rows.get(i);
            Teacher t = new Teacher();
            t.setTeacherId(r.getTeacherId());
            t.setUserId(users.get(i).getUserId());
            t.setDeptId(r.getDeptId());
            t.setName(r.getName());
            t.setTitle(r.getTitle());
            teachers.add(t);
        }
        mapper.batchInsertTeacher(teachers);
    }

    private static <T> List<T> parseExcel(MultipartFile file, Class<T> head) {
        // 先检 magic bytes:.xlsx 实质是 zip,前 2 字节必为 'PK' (0x50 0x4B)。
        // EasyExcel 对部分坏文件会"宽容解析"成空行集合,导致后续校验产生大量误导性 fails;
        // 提前用魔数把不合法文件挡在这一步,直接 9001。
        try {
            byte[] head4 = file.getInputStream().readNBytes(4);
            if (head4.length < 4 || head4[0] != 0x50 || head4[1] != 0x4B) {
                throw new BusinessException(ResultCode.PARAM_INVALID,
                        "Excel 解析失败:不是合法的 .xlsx 文件");
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "无法读取文件");
        }

        try (InputStream is = file.getInputStream()) {
            return EasyExcel.read(is).head(head).sheet().doReadSync();
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            log.warn("Excel 解析失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.PARAM_INVALID,
                    "Excel 解析失败:" + e.getClass().getSimpleName());
        }
    }

    private static ProfileDTO toProfile(StudentImportRow r) {
        ProfileDTO p = new ProfileDTO();
        p.setStudentId(r.getStudentId());
        p.setName(r.getName());
        p.setGender(r.getGender());
        p.setEnrollYear(r.getEnrollYear());
        p.setMajorId(r.getMajorId());
        p.setClassName(r.getClassName());
        return p;
    }

    private static ProfileDTO toProfile(TeacherImportRow r) {
        ProfileDTO p = new ProfileDTO();
        p.setTeacherId(r.getTeacherId());
        p.setName(r.getName());
        p.setDeptId(r.getDeptId());
        p.setTitle(r.getTitle());
        return p;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
