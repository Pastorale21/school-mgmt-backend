package com.school.mgmt.mapper;

import com.school.mgmt.entity.Enrollment;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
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

    /**
     * 插入新选课记录。自增主键回填到 enrollment.enrollmentId。
     * 调用方应预先填好 studentId / offeringId / isRetake / status,enrollTime 由 SQL 端 NOW() 写入。
     */
    int insert(Enrollment enrollment);

    /**
     * 学生在某学期已选(status='selected')课程的总学分。无记录返回 0(SQL 端 COALESCE 兜底)。
     * 用于 stu-4 校验本学期选课学分上限。
     */
    BigDecimal sumCreditsByStudentSemester(
            @Param("studentId") String studentId,
            @Param("semesterId") Integer semesterId
    );

    /**
     * 重修判定:学生历史上是否已完成过同一 course_id 的课程(status='completed')。
     * 返回计数,> 0 即视为重修。
     */
    int countCompletedByStudentCourse(
            @Param("studentId") String studentId,
            @Param("courseId") String courseId
    );
}
