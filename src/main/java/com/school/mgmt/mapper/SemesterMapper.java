package com.school.mgmt.mapper;

import com.school.mgmt.entity.Semester;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface SemesterMapper {

    Semester findCurrent();

    Semester findById(Integer semesterId);

    List<Semester> findByIds(@Param("ids") Collection<Integer> ids);
}
