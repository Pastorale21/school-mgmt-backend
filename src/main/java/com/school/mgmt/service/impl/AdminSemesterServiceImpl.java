package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.dto.admin.AdminSemesterVO;
import com.school.mgmt.dto.admin.SemesterCreateDTO;
import com.school.mgmt.dto.admin.SemesterUpdateDTO;
import com.school.mgmt.entity.Semester;
import com.school.mgmt.mapper.AdminSemesterMapper;
import com.school.mgmt.service.AdminSemesterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * adm-S1~S5 学期 CRUD + 设当前 + 切换 phase。
 *
 * 决策 B 状态机:
 *   not_started → enrolling → teaching → grading → finished
 *   严格模式只允许前进一步;force=true 跳过状态机检查(但 phase 取值仍要 ∈ ENUM,由 DTO 注解保障)
 *
 * 决策 E 不校验日期重叠(夏短学期可能与春秋重叠),只校验单学期 start < end
 *
 * 决策 F 设当前 = 事务 + SELECT FOR UPDATE 行锁
 */
@Service
public class AdminSemesterServiceImpl implements AdminSemesterService {

    /** 严格状态机:phase → 允许的下一个 phase 集合。terminal "finished" 不可出。 */
    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "not_started", Set.of("enrolling"),
            "enrolling",   Set.of("teaching"),
            "teaching",    Set.of("grading"),
            "grading",     Set.of("finished"),
            "finished",    Set.of()
    );

    @Autowired
    private AdminSemesterMapper mapper;

    @Override
    public List<AdminSemesterVO> list() {
        return mapper.findAll();
    }

    @Override
    @Transactional
    public void create(SemesterCreateDTO dto) {
        validateDates(dto.getStartDate(), dto.getEndDate());
        if (mapper.countByName(dto.getSemesterName().trim()) > 0) {
            throw new BusinessException(ResultCode.SEMESTER_NAME_EXISTS);
        }
        Semester s = new Semester();
        s.setSemesterName(dto.getSemesterName().trim());
        s.setStartDate(dto.getStartDate());
        s.setEndDate(dto.getEndDate());
        s.setPhase("not_started");
        s.setIsCurrent(0);
        mapper.insert(s);
    }

    @Override
    @Transactional
    public void update(Integer semesterId, SemesterUpdateDTO dto) {
        if (semesterId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findById(semesterId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        validateDates(dto.getStartDate(), dto.getEndDate());
        if (mapper.countByNameExcludingId(dto.getSemesterName().trim(), semesterId) > 0) {
            throw new BusinessException(ResultCode.SEMESTER_NAME_EXISTS);
        }
        Semester s = new Semester();
        s.setSemesterId(semesterId);
        s.setSemesterName(dto.getSemesterName().trim());
        s.setStartDate(dto.getStartDate());
        s.setEndDate(dto.getEndDate());
        mapper.update(s);
    }

    /**
     * 决策 F:事务 + SELECT FOR UPDATE 序列化并发。
     * 若目标已经是 current,直接幂等返回;否则:
     *   1) FOR UPDATE 锁住现任 current(可能 0 行,锁 gap)
     *   2) UPDATE 现任 → 0
     *   3) UPDATE 目标 → 1
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setCurrent(Integer semesterId) {
        if (semesterId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        Semester target = mapper.findById(semesterId);
        if (target == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        if ("finished".equals(target.getPhase())) {
            throw new BusinessException(ResultCode.SEMESTER_FINISHED_CANNOT_CURRENT);
        }
        if (target.getIsCurrent() != null && target.getIsCurrent() == 1) {
            return; // 幂等
        }
        // 行锁:0 行也锁 gap,串行化并发请求
        mapper.lockCurrentForUpdate();
        mapper.clearCurrent();
        mapper.setCurrent(semesterId);
    }

    @Override
    @Transactional
    public void updatePhase(Integer semesterId, String targetPhase, boolean force) {
        if (semesterId == null || targetPhase == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        Semester current = mapper.findById(semesterId);
        if (current == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        if (!force) {
            Set<String> allowedNext = ALLOWED_TRANSITIONS.getOrDefault(current.getPhase(), Set.of());
            if (!allowedNext.contains(targetPhase)) {
                throw new BusinessException(ResultCode.SEMESTER_PHASE_TRANSITION_INVALID,
                        "phase 迁移非法: " + current.getPhase() + " → " + targetPhase
                                + ",如需强制可加 force=true");
            }
        }
        // force=true 时跳过状态机,但 phase 取值已由 DTO @Pattern 校验过

        mapper.updatePhase(semesterId, targetPhase);

        // 决策 B 特殊:phase 切到 finished 时,保留 is_current 不动 —— 让 admin 自己 S4 切走
    }

    private static void validateDates(java.time.LocalDate start, java.time.LocalDate end) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new BusinessException(ResultCode.SEMESTER_DATE_INVALID);
        }
    }
}
