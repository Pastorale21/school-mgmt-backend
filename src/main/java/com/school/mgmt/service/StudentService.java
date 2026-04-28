package com.school.mgmt.service;

import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.dto.response.AvailableCourseResponse;
import com.school.mgmt.dto.response.MyGradesResponse;
import com.school.mgmt.dto.response.ScheduleEntry;
import com.school.mgmt.dto.response.StudentProfileResponse;

import java.util.List;

public interface StudentService {

    StudentProfileResponse getProfile();

    PageResponse<AvailableCourseResponse> listAvailableCourses(
            Integer semesterId, String keyword, String courseType, int page, int pageSize);

    AvailableCourseResponse getCourseDetail(Integer offeringId);

    /**
     * stu-4 选课。完整 7 步业务校验见实现类。
     * @return 新建的 enrollment_id
     */
    Integer enrollCourse(Integer offeringId);

    void dropEnrollment(Integer enrollmentId);

    List<ScheduleEntry> getMySchedule(Integer semesterId);

    MyGradesResponse getMyGrades(Integer semesterId);
}
