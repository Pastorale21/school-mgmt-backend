package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.AdminCourseVO;
import com.school.mgmt.dto.admin.CourseCreateDTO;
import com.school.mgmt.dto.admin.CourseUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminCourseService;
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

/**
 * admin - course
 *
 * <p>课程管理 CRUD,5 接口:列表(筛选 dept / type / keyword,含 offering 关联统计)/
 * 详情 / 新增(权重和必须 == 1.0,BigDecimal compareTo 校验)/ 修改 / 删除(删前 offering FK 检查)。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>3010-3012(课程专属),复用 9001 / 9002
 *
 * @author school-mgmt
 * @since Step 4b-2-①
 */
@RestController
@RequestMapping("/api/admin/courses")
@RequiresRole(Role.ADMIN)
public class AdminCourseController {

    @Autowired
    private AdminCourseService service;

    @GetMapping
    public Result<PageResponse<AdminCourseVO>> list(
            @RequestParam(value = "dept_id",     required = false) Integer deptId,
            @RequestParam(value = "course_type", required = false) String  courseType,
            @RequestParam(value = "keyword",     required = false) String  keyword,
            @RequestParam(value = "page",        required = false, defaultValue = "1")  Integer page,
            @RequestParam(value = "page_size",   required = false, defaultValue = "20") Integer pageSize
    ) {
        return Result.ok(service.list(deptId, courseType, keyword, page, pageSize));
    }

    @GetMapping("/{course_id}")
    public Result<AdminCourseVO> detail(@PathVariable("course_id") String courseId) {
        return Result.ok(service.detail(courseId));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid CourseCreateDTO dto) {
        service.create(dto);
        return Result.ok();
    }

    @PutMapping("/{course_id}")
    public Result<Void> update(@PathVariable("course_id") String courseId,
                               @RequestBody @Valid CourseUpdateDTO dto) {
        service.update(courseId, dto);
        return Result.ok();
    }

    @DeleteMapping("/{course_id}")
    public Result<Void> delete(@PathVariable("course_id") String courseId) {
        service.delete(courseId);
        return Result.ok();
    }
}
