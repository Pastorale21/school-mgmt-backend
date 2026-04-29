package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.ImportResultVO;
import com.school.mgmt.dto.admin.UserCreateDTO;
import com.school.mgmt.dto.admin.UserDetailVO;
import com.school.mgmt.dto.admin.UserListVO;
import com.school.mgmt.dto.admin.UserStatusDTO;
import com.school.mgmt.dto.admin.UserUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * adm-U1 ~ U6 用户管理。类级 @RequiresRole(ADMIN)。
 *
 * GET 接口的 query 参数全部用 @RequestParam("snake_case") 显式映射 ——
 * Spring BeanWrapper 不走 Jackson SnakeCase 策略,4b-1-① 踩过这个坑。
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiresRole(Role.ADMIN)
public class AdminUserController {

    @Autowired
    private AdminUserService service;

    @GetMapping
    public Result<PageResponse<UserListVO>> list(
            @RequestParam(value = "role",      required = false) String  role,
            @RequestParam(value = "keyword",   required = false) String  keyword,
            @RequestParam(value = "status",    required = false) Integer status,
            @RequestParam(value = "page",      required = false, defaultValue = "1")  Integer page,
            @RequestParam(value = "page_size", required = false, defaultValue = "20") Integer pageSize
    ) {
        return Result.ok(service.list(role, keyword, status, page, pageSize));
    }

    @GetMapping("/{user_id}")
    public Result<UserDetailVO> detail(@PathVariable("user_id") Integer userId) {
        return Result.ok(service.detail(userId));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody @Valid UserCreateDTO dto) {
        Integer id = service.create(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("user_id", id);
        return Result.ok(data);
    }

    @PutMapping("/{user_id}")
    public Result<Void> update(@PathVariable("user_id") Integer userId,
                               @RequestBody @Valid UserUpdateDTO dto) {
        service.update(userId, dto);
        return Result.ok();
    }

    @PutMapping("/{user_id}/status")
    public Result<Void> updateStatus(@PathVariable("user_id") Integer userId,
                                     @RequestBody @Valid UserStatusDTO dto) {
        service.updateStatus(userId, dto.getStatus());
        return Result.ok();
    }

    @PostMapping("/{user_id}/reset-password")
    public Result<Map<String, String>> resetPassword(@PathVariable("user_id") Integer userId) {
        String newPassword = service.resetPassword(userId);
        Map<String, String> data = new HashMap<>();
        data.put("new_password", newPassword);
        return Result.ok(data);
    }

    /**
     * adm-U7:Excel 批量导入。multipart/form-data。
     * role 决定 Excel 字段集(student / teacher);本批不支持 admin 批量。
     *
     * 行级错误整批 reject(决策 Y3 全或全无),返回 fails 明细;整文件错抛 9001。
     */
    @PostMapping("/import")
    public Result<ImportResultVO> importUsers(
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {
        return Result.ok(service.importUsers(role, file));
    }
}
