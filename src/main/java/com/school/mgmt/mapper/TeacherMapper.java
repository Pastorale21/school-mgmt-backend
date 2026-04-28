package com.school.mgmt.mapper;

import com.school.mgmt.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface TeacherMapper {

    Teacher findByUserId(Integer userId);

    Teacher findById(String teacherId);

    List<Teacher> findByIds(@Param("ids") Collection<String> ids);
}
