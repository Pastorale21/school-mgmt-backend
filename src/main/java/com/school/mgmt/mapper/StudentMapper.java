package com.school.mgmt.mapper;

import com.school.mgmt.entity.Student;

public interface StudentMapper {

    Student findByUserId(Integer userId);

    Student findById(String studentId);
}
