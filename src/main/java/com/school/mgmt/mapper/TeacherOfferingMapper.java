package com.school.mgmt.mapper;

import com.school.mgmt.dto.teacher.TeacherOfferingRow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教师视角的 offering 查询。命名按"角色-资源",跟通用 CourseOfferingMapper 区分,
 * 避免 view-shape SQL 跟 entity-shape SQL 混在一起。
 *
 * 主查询:offering + course + 4 个聚合 count 子查询,投影到 TeacherOfferingRow。
 * 排课信息(course_schedule)由 Service 层调通用 CourseScheduleMapper.findByOfferingIds 二次拉取,
 * 不在主查询里 JOIN——一个 offering 多时间段会让结果行数翻倍,4 个 count 全错。
 */
public interface TeacherOfferingMapper {

    List<TeacherOfferingRow> selectByTeacher(
            @Param("teacherId") String teacherId,
            @Param("semesterId") Integer semesterId
    );
}
