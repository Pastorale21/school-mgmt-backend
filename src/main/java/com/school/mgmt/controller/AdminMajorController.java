package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.MajorCreateDTO;
import com.school.mgmt.dto.admin.MajorQueryDTO;
import com.school.mgmt.dto.admin.MajorUpdateDTO;
import com.school.mgmt.dto.admin.MajorVO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminMajorService;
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

@RestController
@RequestMapping("/api/admin/majors")
@RequiresRole(Role.ADMIN)
public class AdminMajorController {

    @Autowired
    private AdminMajorService service;

    @GetMapping
    public Result<PageResponse<MajorVO>> list(
            @RequestParam(value = "dept_id", required = false) Integer deptId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "page_size", required = false, defaultValue = "20") Integer pageSize
    ) {
        MajorQueryDTO q = new MajorQueryDTO();
        q.setDeptId(deptId);
        q.setKeyword(keyword);
        q.setPage(page);
        q.setPageSize(pageSize);
        return Result.ok(service.list(q));
    }

    @GetMapping("/{major_id}")
    public Result<MajorVO> detail(@PathVariable("major_id") Integer majorId) {
        return Result.ok(service.detail(majorId));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody @Valid MajorCreateDTO dto) {
        Integer id = service.create(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("major_id", id);
        return Result.ok(data);
    }

    @PutMapping("/{major_id}")
    public Result<Void> update(@PathVariable("major_id") Integer majorId,
                               @RequestBody @Valid MajorUpdateDTO dto) {
        service.update(majorId, dto);
        return Result.ok();
    }

    @DeleteMapping("/{major_id}")
    public Result<Void> delete(@PathVariable("major_id") Integer majorId) {
        service.delete(majorId);
        return Result.ok();
    }
}
