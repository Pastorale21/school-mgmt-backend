package com.school.mgmt.service;

import com.school.mgmt.dto.admin.AdminCourseVO;
import com.school.mgmt.dto.admin.CourseCreateDTO;
import com.school.mgmt.dto.admin.CourseUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;

public interface AdminCourseService {

    PageResponse<AdminCourseVO> list(Integer deptId, String courseType, String keyword,
                                     Integer page, Integer pageSize);

    AdminCourseVO detail(String courseId);

    /**
     * 错误码:
     *   COURSE_ID_EXISTS(3010)        course_id 已存在
     *   COURSE_WEIGHT_INVALID(3011)   regular + exam ≠ 1.0
     *   PARAM_INVALID(9001)           dept_id 不存在 / 字段格式错
     */
    void create(CourseCreateDTO dto);

    /**
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)     course_id 不存在
     *   COURSE_WEIGHT_INVALID(3011)
     *   PARAM_INVALID(9001)          dept_id 不存在
     */
    void update(String courseId, CourseUpdateDTO dto);

    /**
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)
     *   COURSE_REFERENCED(3012)      被 course_offering 引用,msg 含具体数字
     */
    void delete(String courseId);
}
