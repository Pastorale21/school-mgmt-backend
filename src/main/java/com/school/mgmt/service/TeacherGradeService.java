package com.school.mgmt.service;

import com.school.mgmt.dto.teacher.GradeBatchResult;
import com.school.mgmt.dto.teacher.GradeUpsertRequest;

public interface TeacherGradeService {

    /**
     * tea-3:批量录入/修改成绩。
     *
     * 顶层错误(整体事务回滚,直接抛 BusinessException):
     *   PARAM_INVALID(9001)             grades 为空
     *   FORBIDDEN(1004)                 offering 不属于当前教师
     *   RESOURCE_NOT_FOUND(9002)        offering 不存在
     *   GRADE_NOT_GRADING_PHASE(5001)   学期不在 grading 阶段
     *
     * 单条错误(收集进 fails,事务继续):
     *   分数超出范围、已提交不可改、enrollment 不在此 offering、学生已退课、
     *   平时/考试分缺一,等等。msg 直接给前端展示。
     */
    GradeBatchResult upsertGrades(Integer offeringId, GradeUpsertRequest req);

    /**
     * tea-4:整门课成绩提交(draft → submitted)。原子操作。
     *
     * 错误码:
     *   FORBIDDEN(1004)                       offering 不属于当前教师
     *   RESOURCE_NOT_FOUND(9002)              offering 不存在
     *   GRADE_NOT_GRADING_PHASE(5001)         学期不在 grading 阶段
     *   GRADE_INCOMPLETE(5004)                有学生没录成绩(优先于 5005)
     *   GRADE_ALREADY_SUBMITTED_BATCH(5005)   有 grade 已是 submitted/audited
     *
     * 0 选课的 offering 不抛异常,直接返回 0。
     *
     * @return 实际从 draft 转为 submitted 的条数
     */
    int submitGrades(Integer offeringId);
}
