package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.AdminScheduleVO;
import com.school.mgmt.entity.CourseSchedule;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 管理员排课 CRUD + 时间冲突全库查询。
 *
 * 决策 B 时间冲突 SQL:三维区间相交(day == day && section 相交 && week 相交)。
 * 教师冲突按 (semester_id, teacher_id) 圈定;教室冲突按 classroom 圈定。
 * excludeOfferingId / excludeScheduleId 用于"修改时排除自己"。
 */
public interface AdminScheduleMapper {

    /** 单 schedule 详情(O6/O7 起手查存在 + 反查 offering_id)。*/
    CourseSchedule findById(@Param("scheduleId") Integer scheduleId);

    /** 同 offering 的所有排课(O5/O6 内部互斥用)。*/
    List<AdminScheduleVO> findByOfferingId(@Param("offeringId") Integer offeringId);

    /** O1 列表组装(IN 一次防 N+1)。*/
    List<AdminScheduleVO> findByOfferingIds(@Param("offeringIds") Collection<Integer> offeringIds);

    /**
     * 教师时间冲突查询。
     * 返回值不为 null 即冲突;Service 用 Optional/null 判断。
     * excludeOfferingId / excludeScheduleId 任一传 null 表示"不排除"。
     */
    Integer findTeacherConflict(@Param("semesterId") Integer semesterId,
                                @Param("teacherId") String teacherId,
                                @Param("dayOfWeek") Integer dayOfWeek,
                                @Param("startSection") Integer startSection,
                                @Param("endSection") Integer endSection,
                                @Param("startWeek") Integer startWeek,
                                @Param("endWeek") Integer endWeek,
                                @Param("excludeOfferingId") Integer excludeOfferingId,
                                @Param("excludeScheduleId") Integer excludeScheduleId);

    /**
     * 教室时间冲突。classroom 为 null 时不查(返回 null)。
     */
    Integer findClassroomConflict(@Param("semesterId") Integer semesterId,
                                  @Param("classroom") String classroom,
                                  @Param("dayOfWeek") Integer dayOfWeek,
                                  @Param("startSection") Integer startSection,
                                  @Param("endSection") Integer endSection,
                                  @Param("startWeek") Integer startWeek,
                                  @Param("endWeek") Integer endWeek,
                                  @Param("excludeOfferingId") Integer excludeOfferingId,
                                  @Param("excludeScheduleId") Integer excludeScheduleId);

    int insert(CourseSchedule schedule);

    /** 批量插入(O2 创建时一次插完所有 schedule)。*/
    int batchInsert(@Param("list") List<CourseSchedule> list);

    int update(CourseSchedule schedule);

    int deleteById(@Param("scheduleId") Integer scheduleId);

    int deleteByOfferingId(@Param("offeringId") Integer offeringId);
}
