package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.stats.GradeBucketVO;
import com.school.mgmt.dto.stats.GradeDistributionVO;
import com.school.mgmt.dto.stats.TeacherOfferingStatsVO;
import com.school.mgmt.entity.CourseOffering;
import com.school.mgmt.entity.Teacher;
import com.school.mgmt.mapper.AdminOfferingMapper;
import com.school.mgmt.mapper.AdminStatsMapper;
import com.school.mgmt.mapper.TeacherMapper;
import com.school.mgmt.mapper.TeacherStatsMapper;
import com.school.mgmt.service.TeacherOfferingService;
import com.school.mgmt.service.TeacherStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4b-4 teacher stats。teacher_id 从 UserContext 取,T2 越权防御走
 * TeacherOfferingService.assertOfferingOwnedByMe(已在 4b-2 实现)。
 */
@Service
public class TeacherStatsServiceImpl implements TeacherStatsService {

    private static final String ROLE = "teacher";

    /** T2 成绩分桶模板。 */
    private static final Map<String, Integer[]> GRADE_BUCKETS = new LinkedHashMap<>();
    static {
        GRADE_BUCKETS.put("[90, 100]", new Integer[]{90, 100});
        GRADE_BUCKETS.put("[80, 90)",  new Integer[]{80, 90});
        GRADE_BUCKETS.put("[70, 80)",  new Integer[]{70, 80});
        GRADE_BUCKETS.put("[60, 70)",  new Integer[]{60, 70});
        GRADE_BUCKETS.put("[0, 60)",   new Integer[]{0, 60});
    }

    @Autowired
    private TeacherStatsMapper mapper;

    @Autowired
    private AdminStatsMapper adminStatsMapper;  // 复用 findCurrentSemesterId

    @Autowired
    private TeacherOfferingService offeringService;  // 复用 assertOfferingOwnedByMe

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private AdminOfferingMapper offeringMapper;  // 拿 offering meta(course_name)

    @Override
    public List<TeacherOfferingStatsVO> myOfferingsStats(Integer semesterId) {
        UserContext.requireRole(ROLE);
        String teacherId = currentTeacherId();
        Integer sid = semesterId != null ? semesterId : adminStatsMapper.findCurrentSemesterId();
        if (sid == null) return List.of();

        List<TeacherOfferingStatsVO> rows = mapper.myOfferingsStats(teacherId, sid);
        // pass_rate = passing_count / audited_count(分母 0 时 null,即没成绩没法算)
        for (TeacherOfferingStatsVO r : rows) {
            long audited = r.getAuditedCount() == null ? 0 : r.getAuditedCount();
            Long passing = r.getPassingCount();
            if (audited == 0 || passing == null) {
                r.setPassRate(null);
            } else {
                r.setPassRate(BigDecimal.valueOf(passing)
                        .divide(BigDecimal.valueOf(audited), 4, RoundingMode.HALF_UP));
            }
        }
        return rows;
    }

    @Override
    public GradeDistributionVO gradeDistribution(Integer offeringId) {
        UserContext.requireRole(ROLE);
        // 越权防御:复用 4b-2 的 assertOfferingOwnedByMe(校验存在 + 归属)
        offeringService.assertOfferingOwnedByMe(offeringId);

        CourseOffering off = offeringMapper.findById(offeringId);
        if (off == null) {
            // assertOfferingOwnedByMe 已经保过一次,这里仅兜底
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 拿 course_name 给 VO 摘要
        String courseName = offeringMapper.findVOById(offeringId).getCourseName();
        long auditedCount = mapper.countAuditedByOffering(offeringId);

        List<GradeBucketVO> raw = mapper.gradeDistribution(offeringId);
        Map<String, GradeBucketVO> byLabel = new LinkedHashMap<>();
        for (GradeBucketVO b : raw) {
            byLabel.put(b.getRangeLabel(), b);
        }
        java.util.List<GradeBucketVO> buckets = new java.util.ArrayList<>();
        for (Map.Entry<String, Integer[]> e : GRADE_BUCKETS.entrySet()) {
            String label = e.getKey();
            Integer[] bounds = e.getValue();
            GradeBucketVO existing = byLabel.get(label);
            long count = existing != null ? existing.getCount() : 0L;
            buckets.add(new GradeBucketVO(label, bounds[0], bounds[1], count));
        }

        GradeDistributionVO vo = new GradeDistributionVO();
        vo.setOfferingId(offeringId);
        vo.setCourseName(courseName);
        vo.setAuditedCount(auditedCount);
        vo.setBuckets(buckets);
        return vo;
    }

    private String currentTeacherId() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        Teacher t = teacherMapper.findByUserId(userId);
        if (t == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return t.getTeacherId();
    }
}
