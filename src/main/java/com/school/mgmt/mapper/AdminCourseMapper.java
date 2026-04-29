package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.AdminCourseVO;
import com.school.mgmt.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理员视角的 course CRUD,与基础 CourseMapper 拆分(基础给 stu/tea 模块查 course 详情用)。
 */
public interface AdminCourseMapper {

    long countList(@Param("deptId") Integer deptId,
                   @Param("courseType") String courseType,
                   @Param("keyword") String keyword);

    List<AdminCourseVO> findList(@Param("deptId") Integer deptId,
                                 @Param("courseType") String courseType,
                                 @Param("keyword") String keyword,
                                 @Param("offset") int offset,
                                 @Param("pageSize") int pageSize);

    AdminCourseVO findVOById(@Param("courseId") String courseId);

    /** course_id 是否已存在(C3 校验)。*/
    long countById(@Param("courseId") String courseId);

    /** dept 是否存在 —— C3/C4 校验外键有效性。*/
    long countDept(@Param("deptId") Integer deptId);

    /** 删除前 FK 检查:被多少个 course_offering 引用。*/
    long countOfferingsByCourseId(@Param("courseId") String courseId);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("courseId") String courseId);
}
