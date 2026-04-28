package com.school.mgmt.mapper;

import com.school.mgmt.entity.Teacher;

public interface TeacherMapper {

    Teacher findByUserId(Integer userId);
}
