package com.school.mgmt.service;

import com.school.mgmt.dto.admin.AdminSemesterVO;
import com.school.mgmt.dto.admin.SemesterCreateDTO;
import com.school.mgmt.dto.admin.SemesterUpdateDTO;

import java.util.List;

public interface AdminSemesterService {

    List<AdminSemesterVO> list();

    void create(SemesterCreateDTO dto);

    void update(Integer semesterId, SemesterUpdateDTO dto);

    /**
     * 设当前学期。事务 + SELECT FOR UPDATE 行锁,允许并发请求被串行化处理。
     *
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)            id 不存在
     *   SEMESTER_FINISHED_CANNOT_CURRENT(3023)  目标 phase=finished
     */
    void setCurrent(Integer semesterId);

    /**
     * 切换学期阶段。force=false(默认)走严格状态机,只能前进一步。
     *
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)
     *   SEMESTER_PHASE_TRANSITION_INVALID(3030)  非法迁移(且 force 非 true)
     */
    void updatePhase(Integer semesterId, String targetPhase, boolean force);
}
