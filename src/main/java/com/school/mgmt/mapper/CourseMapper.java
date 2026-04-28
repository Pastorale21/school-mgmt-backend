package com.school.mgmt.mapper;

import com.school.mgmt.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface CourseMapper {

    Course findById(String courseId);

    List<Course> findByIds(@Param("ids") Collection<String> ids);
}
