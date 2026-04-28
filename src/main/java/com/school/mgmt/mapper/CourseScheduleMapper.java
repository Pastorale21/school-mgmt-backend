package com.school.mgmt.mapper;

import com.school.mgmt.entity.CourseSchedule;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface CourseScheduleMapper {

    List<CourseSchedule> findByOfferingId(Integer offeringId);

    /** 批量查多个 offering 的所有时间段,Service 层按 offeringId 分组,避免 N+1。 */
    List<CourseSchedule> findByOfferingIds(@Param("offeringIds") Collection<Integer> offeringIds);

    /** 学生在某学期已选课的全部时间段(JOIN enrollment + course_offering),用于冲突检测和课表渲染。 */
    List<CourseSchedule> findByStudentAndSemester(
            @Param("studentId") String studentId,
            @Param("semesterId") Integer semesterId
    );
}
