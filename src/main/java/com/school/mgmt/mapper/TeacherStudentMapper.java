package com.school.mgmt.mapper;

import com.school.mgmt.dto.teacher.StudentInOfferingRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教师视角的"看选课名单"查询。
 *
 * 数据来源是 enrollment 表,但带教师视角的多表 JOIN(student + major + grade),
 * 跟 stu 模块的 EnrollmentMapper 完全不同形状,因此独立成 Mapper,
 * 避免一个 Mapper 同时服务两个角色域。
 */
public interface TeacherStudentMapper {

    long countStudentsInOffering(
            @Param("offeringId") Integer offeringId,
            @Param("keyword") String keyword
    );

    List<StudentInOfferingRow> findStudentsInOffering(
            @Param("offeringId") Integer offeringId,
            @Param("keyword") String keyword,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize
    );
}
