package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.AdminOfferingVO;
import com.school.mgmt.entity.CourseOffering;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理员视角的 course_offering CRUD,与基础 CourseOfferingMapper 拆分。
 * 含 admin 列表(JOIN course/teacher/semester 拿 name)、UK 唯一性查询、enrollment 引用计数。
 */
public interface AdminOfferingMapper {

    long countList(@Param("semesterId") Integer semesterId,
                   @Param("courseId") String courseId,
                   @Param("teacherId") String teacherId,
                   @Param("keyword") String keyword);

    List<AdminOfferingVO> findList(@Param("semesterId") Integer semesterId,
                                   @Param("courseId") String courseId,
                                   @Param("teacherId") String teacherId,
                                   @Param("keyword") String keyword,
                                   @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    AdminOfferingVO findVOById(@Param("offeringId") Integer offeringId);

    /** 仅查 entity,不 JOIN(Service 校验阶段用,避免不必要的 JOIN)。*/
    CourseOffering findById(@Param("offeringId") Integer offeringId);

    /** UK (course_id, semester_id, class_section) 是否已被占用。*/
    long countByUk(@Param("courseId") String courseId,
                   @Param("semesterId") Integer semesterId,
                   @Param("classSection") Integer classSection);

    long countByUkExcludingId(@Param("courseId") String courseId,
                              @Param("semesterId") Integer semesterId,
                              @Param("classSection") Integer classSection,
                              @Param("excludeOfferingId") Integer excludeOfferingId);

    /** O4 删除前 FK 检查:活跃 enrollment(status != 'dropped')数。*/
    long countActiveEnrollments(@Param("offeringId") Integer offeringId);

    long countCourse(@Param("courseId") String courseId);

    long countTeacher(@Param("teacherId") String teacherId);

    long countSemester(@Param("semesterId") Integer semesterId);

    /** 用于 phase 矩阵校验:取 semester.phase。*/
    String findSemesterPhase(@Param("semesterId") Integer semesterId);

    int insert(CourseOffering offering);

    int update(CourseOffering offering);

    int deleteById(@Param("offeringId") Integer offeringId);
}
