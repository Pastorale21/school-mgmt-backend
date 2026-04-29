package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.admin.AdminGradeDetailVO;
import com.school.mgmt.dto.admin.AdminGradePendingVO;
import com.school.mgmt.dto.admin.AdminGradeRowVO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.mapper.AdminGradeMapper;
import com.school.mgmt.service.AdminGradeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * adm-G1~G4 成绩审核 Service。
 *
 * 4b-3-① 双重防御架构:
 *   主路径   audit() 在 @Transactional 内显式 CALL recalc_student_gpa
 *   兜底路径 trg_grade_audit_recalc 在 grade 跨入 audited 时自动 CALL
 *   重复执行幂等(同值),双重防御的代价可接受
 *
 * 决策 1:GPA 算法严格档,挂科 0 计入分母 —— 算法在存储过程里(本类不参与计算)
 * 决策 3:audited 是终态,reject 只动 submitted(SQL 层 WHERE 兜底)
 * 决策 8:audit 同时把 enrollment.status 改 completed
 */
@Service
public class AdminGradeServiceImpl implements AdminGradeService {

    private static final Logger log = LoggerFactory.getLogger(AdminGradeServiceImpl.class);

    @Autowired
    private AdminGradeMapper mapper;

    // ===== G1 =====

    @Override
    public PageResponse<AdminGradePendingVO> listPending(Integer semesterId,
                                                         Integer page, Integer pageSize) {
        int p  = (page == null || page < 1) ? 1 : page;
        int ps = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        if (ps > 100) ps = 100;

        long total = mapper.countPending(semesterId);
        if (total == 0) {
            return PageResponse.of(0L, p, ps, Collections.emptyList());
        }
        int offset = (p - 1) * ps;
        List<AdminGradePendingVO> list = mapper.listPending(semesterId, offset, ps);

        for (AdminGradePendingVO row : list) {
            row.setStatusSummary(deriveStatusSummary(
                    row.getStudentCount(), row.getSubmittedCount(), row.getGradedCount()));
        }
        return PageResponse.of(total, p, ps, list);
    }

    // ===== G2 =====

    @Override
    public AdminGradeDetailVO detail(Integer offeringId) {
        if (offeringId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        AdminGradeDetailVO.OfferingMeta meta = mapper.findOfferingMeta(offeringId);
        if (meta == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        List<AdminGradeRowVO> rows = mapper.listGradesByOffering(offeringId);

        AdminGradeDetailVO vo = new AdminGradeDetailVO();
        vo.setOffering(meta);
        vo.setGrades(rows);
        vo.setOverallStatus(deriveOverallStatus(rows));
        return vo;
    }

    // ===== G3 审核 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> audit(Integer offeringId) {
        if (offeringId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.countOffering(offeringId) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 校验:还有未 submit 的 selected enrollment
        if (mapper.countNotSubmitted(offeringId) > 0) {
            throw new BusinessException(ResultCode.GRADE_NOT_SUBMITTED);
        }
        // 防重复:已存在 audited
        if (mapper.countAudited(offeringId) > 0) {
            throw new BusinessException(ResultCode.GRADE_ALREADY_AUDITED);
        }

        Integer adminUserId = UserContext.getUserId();
        if (adminUserId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        // 主路径 4a:UPDATE grade → audited(防御 WHERE status='submitted')
        int auditedCount = mapper.batchAudit(offeringId, adminUserId);

        // 主路径 4b:UPDATE enrollment → completed(决策 8)
        mapper.batchCompleteEnrollments(offeringId);

        // 主路径 4c-d:聚合 student_id 后显式 CALL 存储过程
        // (触发器 trg_grade_audit_recalc 已经在 4a 期间对每行 UPDATE 触发过 CALL,
        //  此处再 CALL 是为了主路径语义清晰 + 兜底防御 —— 重复执行幂等可接受)
        List<String> studentIds = mapper.distinctStudentIdsByOffering(offeringId);
        for (String sid : studentIds) {
            mapper.callRecalcStudentGpa(sid);
        }

        log.info("adm-G3 audit offering={} 审核 {} 条 grade,重算 {} 名 student GPA",
                offeringId, auditedCount, studentIds.size());

        Map<String, Object> data = new HashMap<>();
        data.put("audited_count", auditedCount);
        data.put("students_recalculated", studentIds.size());
        return data;
    }

    // ===== G4 打回 =====

    @Override
    @Transactional
    public Map<String, Object> reject(Integer offeringId, String reason) {
        if (offeringId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.countOffering(offeringId) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        int reverted = mapper.batchReject(offeringId);
        if (reverted == 0) {
            throw new BusinessException(ResultCode.GRADE_NOTHING_TO_REJECT);
        }

        log.info("adm-G4 reject offering={} 打回 {} 条 grade,reason={}",
                offeringId, reverted, reason);

        Map<String, Object> data = new HashMap<>();
        data.put("reverted_count", reverted);
        return data;
    }

    // ===== helpers =====

    /**
     * G1 status_summary 推导。顺序敏感:
     *   submitted_count == student_count       → "all_submitted"
     *   submitted_count > 0 && < student_count  → "partial"
     */
    private static String deriveStatusSummary(Integer studentCount, Integer submittedCount,
                                              Integer gradedCount) {
        int sc = studentCount  == null ? 0 : studentCount;
        int sb = submittedCount == null ? 0 : submittedCount;
        if (sb >= sc && sc > 0)        return "all_submitted";
        if (sb > 0 && sb < sc)         return "partial";
        return "partial"; // 兜底(理论上 G1 已经 HAVING submitted_count > 0,这里到不了 0)
    }

    /**
     * G2 overall_status 推导。
     *   no_data        全行都没 grade
     *   audited        所有 grade 都 audited(完整审完)
     *   all_submitted  所有 grade 都 submitted(待审)
     *   partial        其他混合
     */
    private static String deriveOverallStatus(List<AdminGradeRowVO> rows) {
        if (rows.isEmpty()) return "no_data";
        boolean anyGrade = rows.stream().anyMatch(r -> r.getStatus() != null);
        if (!anyGrade) return "no_data";

        boolean allAudited   = rows.stream().allMatch(r -> "audited".equals(r.getStatus()));
        boolean allSubmitted = rows.stream().allMatch(r -> "submitted".equals(r.getStatus()));
        if (allAudited)   return "audited";
        if (allSubmitted) return "all_submitted";
        return "partial";
    }
}
