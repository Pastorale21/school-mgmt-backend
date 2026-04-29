package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.DeptCreateDTO;
import com.school.mgmt.dto.admin.DeptQueryDTO;
import com.school.mgmt.dto.admin.DeptUpdateDTO;
import com.school.mgmt.dto.admin.DeptVO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminDepartmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * admin - department
 *
 * <p>院系管理 CRUD,5 接口:列表(含 major / teacher / course 关联统计)/ 详情 /
 * 新增 / 修改 / 删除(删前 FK 引用检查,被引用拒绝并返回具体数字 msg)。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>9003 通用操作冲突(无独立段位),复用 9001 / 9002
 *
 * @author school-mgmt
 * @since Step 4b-1-①
 */
@RestController
@RequestMapping("/api/admin/departments")
@RequiresRole(Role.ADMIN)
public class AdminDepartmentController {

    @Autowired
    private AdminDepartmentService service;

    /**
     * 用 @RequestParam 显式映射 snake_case → camelCase,跟 Student/TeacherController 保持一致。
     * 不用 DTO 自动绑定 —— Spring 的 query 字符串绑定走 BeanWrapper,不识别 SnakeCase 策略。
     */
    @GetMapping
    public Result<PageResponse<DeptVO>> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "page_size", required = false, defaultValue = "20") Integer pageSize
    ) {
        DeptQueryDTO q = new DeptQueryDTO();
        q.setKeyword(keyword);
        q.setPage(page);
        q.setPageSize(pageSize);
        return Result.ok(service.list(q));
    }

    @GetMapping("/{dept_id}")
    public Result<DeptVO> detail(@PathVariable("dept_id") Integer deptId) {
        return Result.ok(service.detail(deptId));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody @Valid DeptCreateDTO dto) {
        Integer id = service.create(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("dept_id", id);
        return Result.ok(data);
    }

    @PutMapping("/{dept_id}")
    public Result<Void> update(@PathVariable("dept_id") Integer deptId,
                               @RequestBody @Valid DeptUpdateDTO dto) {
        service.update(deptId, dto);
        return Result.ok();
    }

    @DeleteMapping("/{dept_id}")
    public Result<Void> delete(@PathVariable("dept_id") Integer deptId) {
        service.delete(deptId);
        return Result.ok();
    }
}
