package com.school.mgmt.mapper;

import com.school.mgmt.entity.Grade;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface GradeMapper {

    /**
     * 学生已 audited 成绩。JOIN enrollment 用作过滤条件,投影只取 grade.*。
     * semesterId 为 null 时不过滤学期。
     */
    List<Grade> findAuditedByStudent(
            @Param("studentId") String studentId,
            @Param("semesterId") Integer semesterId
    );
}
