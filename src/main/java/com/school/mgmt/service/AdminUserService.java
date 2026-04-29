package com.school.mgmt.service;

import com.school.mgmt.dto.admin.ImportResultVO;
import com.school.mgmt.dto.admin.UserCreateDTO;
import com.school.mgmt.dto.admin.UserDetailVO;
import com.school.mgmt.dto.admin.UserListVO;
import com.school.mgmt.dto.admin.UserUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AdminUserService {

    PageResponse<UserListVO> list(String role, String keyword, Integer status,
                                  Integer page, Integer pageSize);

    UserDetailVO detail(Integer userId);

    /**
     * 错误码:
     *   USERNAME_EXISTS(2001)
     *   REF_ID_EXISTS(2002)        student_id 或 teacher_id 已被占用
     *   PARAM_INVALID(9001)        profile 缺必填 / role 与 profile 不一致 / major/dept 不存在
     */
    Integer create(UserCreateDTO dto);

    /**
     * 部分更新。决策 D:不允许改 username / role / status / password,前端传了忽略;
     * student_id / teacher_id 也不可改(它们是 profile 表 PK)。
     */
    void update(Integer userId, UserUpdateDTO dto);

    /**
     * 错误码:
     *   CANNOT_DEACTIVATE_SELF(2003)  停用自己
     *   RESOURCE_NOT_FOUND(9002)      user_id 不存在
     */
    void updateStatus(Integer userId, Integer status);

    /**
     * 重置为固定明文 Reset@123,返回该明文给前端展示给用户本人。
     * @return Reset@123
     */
    String resetPassword(Integer userId);

    /**
     * adm-U7 批量导入用户(student 或 teacher)。
     *
     * 决策 Y3 全或全无:
     *   - 应用层先校验全部行(字段格式、Excel 内重复、与 DB 冲突、FK 存在性)
     *   - 任一行有错 → 整批不写 DB,返回 successCount=0 + fails 明细
     *   - 全部通过 → @Transactional 内 batch INSERT,返回 successCount=N
     *
     * 整文件级错误(role 非法、Excel 解析失败、内容空、表头缺字段)抛 BusinessException(9001)。
     */
    ImportResultVO importUsers(String role, MultipartFile file);
}
