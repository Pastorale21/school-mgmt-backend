package com.school.mgmt.service.impl;

import com.school.mgmt.cache.GpaRuleCache;
import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.teacher.EnrollmentWithGradeRow;
import com.school.mgmt.dto.teacher.GradeBatchResult;
import com.school.mgmt.dto.teacher.GradeUpsertItem;
import com.school.mgmt.dto.teacher.GradeUpsertRequest;
import com.school.mgmt.entity.Course;
import com.school.mgmt.entity.CourseOffering;
import com.school.mgmt.entity.Semester;
import com.school.mgmt.mapper.CourseMapper;
import com.school.mgmt.mapper.CourseOfferingMapper;
import com.school.mgmt.mapper.SemesterMapper;
import com.school.mgmt.mapper.TeacherGradeMapper;
import com.school.mgmt.service.TeacherGradeService;
import com.school.mgmt.service.TeacherOfferingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * tea-3 教师批量录成绩实现。
 *
 * 事务模型:整个 upsertGrades 一个 @Transactional。
 *   - 顶层校验(offering / 学期阶段 / course)任一失败 → 抛 → 整体回滚
 *   - 单条失败用 String 返回值收集到 fails,不抛异常,事务继续
 *   - 最终所有"成功"行 commit,"失败"行根本没写 SQL —— 独立成败语义
 *
 * 不在 processOne 上加 @Transactional:
 *   1) 自调用 AOP 不生效
 *   2) 整批应共用一个事务,而不是每条独立(我们靠"失败不写 SQL"达成独立性,
 *      不靠数据库回滚)
 *
 * 维护的冗余字段:
 *   - grade.total_score / grade.gpa — 录成绩时由本 Service 算好写入
 *   - grade.status 强制设为 'draft'(刚录入或重新录入,都回到草稿态)
 */
@Service
public class TeacherGradeServiceImpl implements TeacherGradeService {

    private static final Logger log = LoggerFactory.getLogger(TeacherGradeServiceImpl.class);

    private static final String ROLE = "teacher";
    private static final BigDecimal SCORE_MIN = BigDecimal.ZERO;
    private static final BigDecimal SCORE_MAX = new BigDecimal("100");

    @Autowired
    private TeacherOfferingService offeringService;

    @Autowired
    private CourseOfferingMapper offeringMapper;

    @Autowired
    private SemesterMapper semesterMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private TeacherGradeMapper gradeMapper;

    @Autowired
    private GpaRuleCache gpaRuleCache;

    @Override
    @Transactional
    public GradeBatchResult upsertGrades(Integer offeringId, GradeUpsertRequest req) {
        UserContext.requireRole(ROLE);

        // 顶层校验:offering 归属(同时校验 offeringId 非 null、offering 存在)
        offeringService.assertOfferingOwnedByMe(offeringId);

        if (req == null || req.getGrades() == null || req.getGrades().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }

        // assertOfferingOwnedByMe 已保证存在,这里直接取
        CourseOffering offering = offeringMapper.findById(offeringId);
        if (offering == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        Semester semester = semesterMapper.findById(offering.getSemesterId());
        if (semester == null) {
            // offering.semester_id 引用完整性应由数据库保证,真为 null 是数据不一致
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        if (!"grading".equals(semester.getPhase())) {
            throw new BusinessException(ResultCode.GRADE_NOT_GRADING_PHASE);
        }

        Course course = courseMapper.findById(offering.getCourseId());
        if (course == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }

        // 预加载:一次 SQL 拿全 enrollment + grade 状态
        Map<Integer, EnrollmentWithGradeRow> enrollMap = preloadEnrollments(
                offeringId, req.getGrades());

        // 逐条处理,失败收集
        GradeBatchResult result = new GradeBatchResult();
        for (GradeUpsertItem item : req.getGrades()) {
            String failMsg = processOne(item, course, enrollMap);
            if (failMsg == null) {
                result.setSuccessCount(result.getSuccessCount() + 1);
            } else {
                GradeBatchResult.FailDetail d = new GradeBatchResult.FailDetail();
                d.setEnrollmentId(item == null ? null : item.getEnrollmentId());
                d.setMsg(failMsg);
                result.getFails().add(d);
                result.setFailCount(result.getFailCount() + 1);
            }
        }

        log.info("tea-3 upsertGrades: offering={} success={} fail={}",
                offeringId, result.getSuccessCount(), result.getFailCount());
        return result;
    }

    /** 预加载。enrollmentIds 去重去 null,避免 SQL IN 列表里的脏值。 */
    private Map<Integer, EnrollmentWithGradeRow> preloadEnrollments(
            Integer offeringId, List<GradeUpsertItem> items) {

        List<Integer> ids = items.stream()
                .filter(Objects::nonNull)
                .map(GradeUpsertItem::getEnrollmentId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }

        return gradeMapper.findEnrollmentsWithGrade(offeringId, ids).stream()
                .collect(Collectors.toMap(
                        EnrollmentWithGradeRow::getEnrollmentId,
                        r -> r));
    }

    /**
     * 处理单条,串成校验 + 计算 + upsert。
     * @return null 表示成功;非 null 字符串作为单条失败 msg 入 fails。
     */
    private String processOne(GradeUpsertItem item, Course course,
                              Map<Integer, EnrollmentWithGradeRow> enrollMap) {

        if (item == null) {
            return "成绩项为空";
        }
        if (item.getEnrollmentId() == null) {
            return "enrollment_id 不能为空";
        }

        EnrollmentWithGradeRow ewg = enrollMap.get(item.getEnrollmentId());
        if (ewg == null) {
            // 9002 类:enrollment 不存在或不属于此 offering(SQL 已按 offering_id 过滤)
            return "选课记录不存在或不属于此开课";
        }

        if ("dropped".equals(ewg.getEnrollStatus())) {
            return "学生已退课,不可录成绩";
        }

        String gs = ewg.getGradeStatus();
        if ("submitted".equals(gs) || "audited".equals(gs)) {
            return ResultCode.GRADE_ALREADY_SUBMITTED.getMsg();
        }

        if (item.getRegularScore() == null || item.getExamScore() == null) {
            return "平时分和考试分都必须提供";
        }

        if (outOfRange(item.getRegularScore()) || outOfRange(item.getExamScore())) {
            return ResultCode.GRADE_SCORE_OUT_OF_RANGE.getMsg();
        }

        BigDecimal total = item.getRegularScore().multiply(course.getRegularWeight())
                .add(item.getExamScore().multiply(course.getExamWeight()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal gpa;
        try {
            gpa = gpaRuleCache.calc(total);
        } catch (RuntimeException e) {
            // gpa_rule 表数据不完整(规则未覆盖到此分数),记一条失败而不是整批回滚
            log.warn("GPA rule miss for total={} (enrollmentId={})",
                    total, item.getEnrollmentId(), e);
            return "GPA 规则未覆盖此分数: " + total;
        }

        gradeMapper.upsert(item.getEnrollmentId(),
                item.getRegularScore(), item.getExamScore(),
                total, gpa);
        return null;
    }

    private static boolean outOfRange(BigDecimal score) {
        return score.compareTo(SCORE_MIN) < 0 || score.compareTo(SCORE_MAX) > 0;
    }

    /**
     * tea-4:整门课提交。原子,任一校验失败抛 BusinessException 整体回滚。
     *
     * 校验顺序固定 —— 改了会改变错误码语义:
     *   1) 角色 + 归属
     *   2) 学期 phase
     *   3) 完整性(5004 优先于 5005)
     *   4) 状态都是 draft
     */
    @Override
    @Transactional
    public int submitGrades(Integer offeringId) {
        UserContext.requireRole(ROLE);

        offeringService.assertOfferingOwnedByMe(offeringId);

        CourseOffering offering = offeringMapper.findById(offeringId);
        if (offering == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        Semester semester = semesterMapper.findById(offering.getSemesterId());
        if (semester == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        if (!"grading".equals(semester.getPhase())) {
            throw new BusinessException(ResultCode.GRADE_NOT_GRADING_PHASE);
        }

        List<EnrollmentWithGradeRow> rows = gradeMapper.findAllEnrollmentsWithGrade(offeringId);

        // edge case:0 选课,UPDATE 也是 0,不抛异常
        if (rows.isEmpty()) {
            log.info("tea-4 submitGrades offering={}: 无选课记录,返回 0", offeringId);
            return 0;
        }

        // 5004 先于 5005:LEFT JOIN 不命中 → gradeStatus 为 null → 这条 enrollment 还没录
        boolean anyMissing = rows.stream().anyMatch(r -> r.getGradeStatus() == null);
        if (anyMissing) {
            throw new BusinessException(ResultCode.GRADE_INCOMPLETE);
        }

        boolean anyNotDraft = rows.stream().anyMatch(r -> !"draft".equals(r.getGradeStatus()));
        if (anyNotDraft) {
            throw new BusinessException(ResultCode.GRADE_ALREADY_SUBMITTED_BATCH);
        }

        int affected = gradeMapper.submitGradesByOffering(offeringId);
        log.info("tea-4 submitGrades offering={}: submitted {} rows", offeringId, affected);
        return affected;
    }
}
