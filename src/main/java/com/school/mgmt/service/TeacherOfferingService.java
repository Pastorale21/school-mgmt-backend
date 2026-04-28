package com.school.mgmt.service;

import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.dto.teacher.StudentInOfferingVO;
import com.school.mgmt.dto.teacher.TeacherOfferingVO;

import java.util.List;

public interface TeacherOfferingService {

    /**
     * tea-1:教师查"我开的课"。
     * @param semesterId 可空。null 时返回所有学期的开课。
     */
    List<TeacherOfferingVO> listMyOfferings(Integer semesterId);

    /**
     * tea-2:查某门课的选课名单(分页 + 关键字搜索)。
     */
    PageResponse<StudentInOfferingVO> listStudentsInOffering(
            Integer offeringId, String keyword, int page, int pageSize);

    /**
     * 共用守卫:校验当前登录教师是否拥有该 offering。
     * tea-3 / tea-4 录成绩接口也会调用,放 public 方便复用。
     *
     * 错误码:
     *   PARAM_INVALID(9001)      offeringId 为 null
     *   RESOURCE_NOT_FOUND(9002) offering 不存在
     *   FORBIDDEN(1004)          offering 存在但不属于当前教师
     */
    void assertOfferingOwnedByMe(Integer offeringId);
}
