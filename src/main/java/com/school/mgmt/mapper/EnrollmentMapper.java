package com.school.mgmt.mapper;

import com.school.mgmt.entity.Enrollment;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface EnrollmentMapper {

    Enrollment findById(Integer enrollmentId);

    List<Enrollment> findByIds(@Param("ids") Collection<Integer> ids);

    Enrollment findByStudentAndOffering(
            @Param("studentId") String studentId,
            @Param("offeringId") Integer offeringId
    );

    /** 学生在某学期 status='selected' 的所有 offering_id,用于 stu-2 标 is_enrolled。 */
    List<Integer> findActiveOfferingIdsByStudentSemester(
            @Param("studentId") String studentId,
            @Param("semesterId") Integer semesterId
    );

    /** 退课:同时按 enrollmentId 和 studentId 过滤,WHERE 双校验防越权。 */
    int updateStatus(
            @Param("enrollmentId") Integer enrollmentId,
            @Param("status") String status,
            @Param("studentId") String studentId
    );
}
