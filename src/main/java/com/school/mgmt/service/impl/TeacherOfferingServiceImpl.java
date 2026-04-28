package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.dto.teacher.StudentInOfferingRow;
import com.school.mgmt.dto.teacher.StudentInOfferingVO;
import com.school.mgmt.dto.teacher.TeacherOfferingRow;
import com.school.mgmt.dto.teacher.TeacherOfferingVO;
import com.school.mgmt.entity.CourseOffering;
import com.school.mgmt.entity.CourseSchedule;
import com.school.mgmt.entity.Teacher;
import com.school.mgmt.mapper.CourseOfferingMapper;
import com.school.mgmt.mapper.CourseScheduleMapper;
import com.school.mgmt.mapper.TeacherMapper;
import com.school.mgmt.mapper.TeacherOfferingMapper;
import com.school.mgmt.mapper.TeacherStudentMapper;
import com.school.mgmt.service.TeacherOfferingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * tea-1 教师"我开的课"列表实现。
 *
 * 角色守卫双保险:
 *   1) Controller 类级 @RequiresRole(Role.TEACHER) — AOP 第一道
 *   2) 本类 listMyOfferings 第一行 UserContext.requireRole(ROLE) — Service 第二道
 * 即使将来有人去掉 Controller 注解,Service 仍能挡住非教师调用。
 *
 * grade_status 在 Service 层算(if/else 链可读性优先,SQL 不做 CASE WHEN)。
 */
@Service
public class TeacherOfferingServiceImpl implements TeacherOfferingService {

    private static final String ROLE = "teacher";

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private TeacherOfferingMapper teacherOfferingMapper;

    @Autowired
    private CourseScheduleMapper scheduleMapper;

    @Autowired
    private CourseOfferingMapper offeringMapper;

    @Autowired
    private TeacherStudentMapper teacherStudentMapper;

    @Override
    public List<TeacherOfferingVO> listMyOfferings(Integer semesterId) {
        UserContext.requireRole(ROLE);
        Teacher teacher = currentTeacher();

        List<TeacherOfferingRow> rows =
                teacherOfferingMapper.selectByTeacher(teacher.getTeacherId(), semesterId);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }

        // 二次查 schedules,Service 层按 offeringId 分组拼回去
        Set<Integer> offeringIds = rows.stream()
                .map(TeacherOfferingRow::getOfferingId)
                .collect(Collectors.toSet());
        Map<Integer, List<CourseSchedule>> schedulesByOffering =
                scheduleMapper.findByOfferingIds(offeringIds).stream()
                        .collect(Collectors.groupingBy(CourseSchedule::getOfferingId));

        List<TeacherOfferingVO> result = new ArrayList<>(rows.size());
        for (TeacherOfferingRow row : rows) {
            TeacherOfferingVO vo = new TeacherOfferingVO();
            vo.setOfferingId(row.getOfferingId());
            vo.setCourseId(row.getCourseId());
            vo.setCourseName(row.getCourseName());
            vo.setClassSection(row.getClassSection());
            vo.setCredits(row.getCredits());
            vo.setCapacity(row.getCapacity());
            vo.setCurrentCount(row.getCurrentCount());

            List<CourseSchedule> mySchedules =
                    schedulesByOffering.getOrDefault(row.getOfferingId(), Collections.emptyList());
            vo.setSchedules(mySchedules.stream().map(this::toScheduleItem).toList());

            vo.setGradeStatus(calcGradeStatus(
                    nz(row.getEnrollCnt()),
                    nz(row.getGradeCnt()),
                    nz(row.getSubmittedCnt()),
                    nz(row.getAuditedCnt())
            ));
            result.add(vo);
        }
        return result;
    }

    @Override
    public PageResponse<StudentInOfferingVO> listStudentsInOffering(
            Integer offeringId, String keyword, int page, int pageSize) {

        // requireRole 在 assertOfferingOwnedByMe 内部也会再调一次,这里写一次让 Service 入口
        // 一眼看到角色门禁(纵深防御惯例,跟 stu 模块对齐)。
        UserContext.requireRole(ROLE);
        assertOfferingOwnedByMe(offeringId);

        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 20;
        if (pageSize > 100) pageSize = 100;

        // keyword 空字符归一化为 null,让 MyBatis <if test="keyword != null and keyword != ''"> 一致触发
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) keyword = null;
        }

        long total = teacherStudentMapper.countStudentsInOffering(offeringId, keyword);
        if (total == 0) {
            return PageResponse.of(0L, page, pageSize, Collections.emptyList());
        }

        int offset = (page - 1) * pageSize;
        List<StudentInOfferingRow> rows =
                teacherStudentMapper.findStudentsInOffering(offeringId, keyword, offset, pageSize);

        List<StudentInOfferingVO> list = rows.stream().map(this::rowToVO).toList();
        return PageResponse.of(total, page, pageSize, list);
    }

    @Override
    public void assertOfferingOwnedByMe(Integer offeringId) {
        UserContext.requireRole(ROLE);
        if (offeringId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        CourseOffering offering = offeringMapper.findById(offeringId);
        if (offering == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        String myId = currentTeacher().getTeacherId();
        if (!myId.equals(offering.getTeacherId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    private StudentInOfferingVO rowToVO(StudentInOfferingRow r) {
        StudentInOfferingVO v = new StudentInOfferingVO();
        v.setEnrollmentId(r.getEnrollmentId());
        v.setStudentId(r.getStudentId());
        v.setName(r.getName());
        v.setClassName(r.getClassName());
        v.setMajorName(r.getMajorName());
        // TINYINT(0/1) → Boolean,null 安全
        v.setIsRetake(r.getIsRetake() != null && r.getIsRetake() == 1);
        v.setRegularScore(r.getRegularScore());
        v.setExamScore(r.getExamScore());
        v.setTotalScore(r.getTotalScore());
        v.setGradeStatus(r.getGradeStatus());
        return v;
    }

    /**
     * grade_status 推导。顺序敏感,自上而下短路。
     *   not_started — 没人选 / 没成绩行
     *   audited     — 全部审核通过
     *   submitted   — 全部已提交或更高(submitted + audited 凑齐总数)
     *   partial     — 上述都不满足,有些有有些没
     */
    private String calcGradeStatus(int enrollCnt, int gradeCnt, int submittedCnt, int auditedCnt) {
        if (enrollCnt == 0 || gradeCnt == 0)         return "not_started";
        if (auditedCnt == enrollCnt)                  return "audited";
        if (submittedCnt + auditedCnt == enrollCnt)   return "submitted";
        return "partial";
    }

    private TeacherOfferingVO.ScheduleItem toScheduleItem(CourseSchedule s) {
        TeacherOfferingVO.ScheduleItem item = new TeacherOfferingVO.ScheduleItem();
        item.setDayOfWeek(s.getDayOfWeek());
        item.setStartSection(s.getStartSection());
        item.setEndSection(s.getEndSection());
        item.setStartWeek(s.getStartWeek());
        item.setEndWeek(s.getEndWeek());
        item.setClassroom(s.getClassroom());
        return item;
    }

    /** 跟 StudentServiceImpl.currentStudent() 同一套路:userId 缺失抛 1002,实体缺失抛 9999。 */
    private Teacher currentTeacher() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        Teacher t = teacherMapper.findByUserId(userId);
        if (t == null) {
            // 登录态有 user_id 但查不到 teacher 记录 —— 数据不一致,理论上不可能
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return t;
    }

    /** null-safe 取整。MySQL COUNT(*) 不会返 NULL,但 boxed Integer 防御性处理。 */
    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }
}
