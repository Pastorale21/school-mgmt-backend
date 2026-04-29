package com.school.mgmt.service;

import com.school.mgmt.dto.admin.AdminOfferingVO;
import com.school.mgmt.dto.admin.OfferingCreateDTO;
import com.school.mgmt.dto.admin.OfferingUpdateDTO;
import com.school.mgmt.dto.admin.ScheduleCreateDTO;
import com.school.mgmt.dto.admin.ScheduleUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;

public interface AdminOfferingService {

    PageResponse<AdminOfferingVO> list(Integer semesterId, String courseId, String teacherId,
                                       String keyword, Integer page, Integer pageSize);

    /**
     * 错误码:
     *   OFFERING_PHASE_FORBIDDEN(3040)  semester.phase != not_started
     *   RESOURCE_NOT_FOUND(9002)        course / teacher / semester 不存在
     *   OFFERING_EXISTS(3001)           UK 冲突
     *   TEACHER_TIME_CONFLICT(3002)     教师冲突(内部互斥或全库)
     *   CLASSROOM_TIME_CONFLICT(3003)   教室冲突
     *   PARAM_INVALID(9001)             schedule 字段范围错(start>end 等跨字段)
     * @return 新生成的 offering_id
     */
    Integer create(OfferingCreateDTO dto);

    /**
     * 部分更新 teacher_id / class_section / capacity。其余字段忽略。
     */
    void update(Integer offeringId, OfferingUpdateDTO dto);

    /**
     * 错误码:
     *   OFFERING_PHASE_FORBIDDEN(3040)
     *   OFFERING_HAS_ENROLLMENTS(3042)
     */
    void delete(Integer offeringId);

    /** O5 加排课。返回新 schedule_id。*/
    Integer addSchedule(Integer offeringId, ScheduleCreateDTO dto);

    /** O6 改排课。*/
    void updateSchedule(Integer scheduleId, ScheduleUpdateDTO dto);

    /** O7 删排课。*/
    void deleteSchedule(Integer scheduleId);
}
