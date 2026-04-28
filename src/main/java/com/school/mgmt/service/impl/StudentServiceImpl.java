package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.dto.response.AvailableCourseResponse;
import com.school.mgmt.dto.response.CourseGrade;
import com.school.mgmt.dto.response.MyGradesResponse;
import com.school.mgmt.dto.response.ScheduleEntry;
import com.school.mgmt.dto.response.ScheduleItem;
import com.school.mgmt.dto.response.SemesterGrades;
import com.school.mgmt.dto.response.StudentProfileResponse;
import com.school.mgmt.entity.Course;
import com.school.mgmt.entity.CourseOffering;
import com.school.mgmt.entity.CourseSchedule;
import com.school.mgmt.entity.Department;
import com.school.mgmt.entity.Enrollment;
import com.school.mgmt.entity.Grade;
import com.school.mgmt.entity.Major;
import com.school.mgmt.entity.Semester;
import com.school.mgmt.entity.Student;
import com.school.mgmt.entity.Teacher;
import com.school.mgmt.mapper.CourseMapper;
import com.school.mgmt.mapper.CourseOfferingMapper;
import com.school.mgmt.mapper.CourseScheduleMapper;
import com.school.mgmt.mapper.DepartmentMapper;
import com.school.mgmt.mapper.EnrollmentMapper;
import com.school.mgmt.mapper.GradeMapper;
import com.school.mgmt.mapper.MajorMapper;
import com.school.mgmt.mapper.SemesterMapper;
import com.school.mgmt.mapper.StudentMapper;
import com.school.mgmt.mapper.TeacherMapper;
import com.school.mgmt.service.StudentService;
import com.school.mgmt.util.ScheduleConflictChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学生模块服务实现。
 *
 * 维护的冗余字段:
 *   - course_offering.current_count  退课成功后 -1(stu-5)
 *
 * 角色:本类所有公共方法第一行调 UserContext.requireRole("student"),非学生角色统一返 1004。
 */
@Service
public class StudentServiceImpl implements StudentService {

    private static final String ROLE = "student";
    private static final BigDecimal MIN_PASS = new BigDecimal("60");

    @Autowired private StudentMapper studentMapper;
    @Autowired private TeacherMapper teacherMapper;
    @Autowired private DepartmentMapper departmentMapper;
    @Autowired private MajorMapper majorMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private SemesterMapper semesterMapper;
    @Autowired private CourseOfferingMapper offeringMapper;
    @Autowired private CourseScheduleMapper scheduleMapper;
    @Autowired private EnrollmentMapper enrollmentMapper;
    @Autowired private GradeMapper gradeMapper;

    /**
     * 本学期选课学分上限。从 application.yml 注入,默认 30。
     * Spring 的 ConversionService 自动把 String → BigDecimal。
     */
    @Value("${school.enroll.max-credits-per-semester:30}")
    private BigDecimal maxCreditsPerSemester;

    // ---------- stu-1 ----------

    @Override
    public StudentProfileResponse getProfile() {
        UserContext.requireRole(ROLE);
        Student student = currentStudent();
        Major major = majorMapper.findById(student.getMajorId());
        Department dept = (major == null) ? null : departmentMapper.findById(major.getDeptId());

        StudentProfileResponse resp = new StudentProfileResponse();
        resp.setStudentId(student.getStudentId());
        resp.setName(student.getName());
        resp.setGender(student.getGender());
        resp.setEnrollYear(student.getEnrollYear());
        resp.setClassName(student.getClassName());
        resp.setMajorName(major == null ? null : major.getMajorName());
        resp.setDeptName(dept == null ? null : dept.getDeptName());
        resp.setTotalCredits(student.getTotalCredits());
        resp.setGpa(student.getGpa());
        return resp;
    }

    // ---------- stu-2 ----------

    @Override
    public PageResponse<AvailableCourseResponse> listAvailableCourses(
            Integer semesterId, String keyword, String courseType, int page, int pageSize) {
        UserContext.requireRole(ROLE);

        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 20;
        if (pageSize > 100) pageSize = 100;

        Integer semId = (semesterId != null) ? semesterId : currentSemesterId();
        String studentId = currentStudent().getStudentId();

        long total = offeringMapper.countAvailable(semId, keyword, courseType);
        if (total == 0) {
            return PageResponse.of(0L, page, pageSize, Collections.emptyList());
        }

        int offset = (page - 1) * pageSize;
        List<CourseOffering> offerings = offeringMapper.findAvailable(semId, keyword, courseType, offset, pageSize);
        if (offerings.isEmpty()) {
            return PageResponse.of(total, page, pageSize, Collections.emptyList());
        }

        // 批量补 course / teacher / schedules
        Set<String> courseIds = offerings.stream().map(CourseOffering::getCourseId).collect(Collectors.toSet());
        Set<String> teacherIds = offerings.stream().map(CourseOffering::getTeacherId).collect(Collectors.toSet());
        Set<Integer> offeringIds = offerings.stream().map(CourseOffering::getOfferingId).collect(Collectors.toSet());

        Map<String, Course> coursesById = courseMapper.findByIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getCourseId, c -> c));
        Map<String, Teacher> teachersById = teacherMapper.findByIds(teacherIds).stream()
                .collect(Collectors.toMap(Teacher::getTeacherId, t -> t));
        Map<Integer, List<CourseSchedule>> schedulesByOffering = scheduleMapper.findByOfferingIds(offeringIds).stream()
                .collect(Collectors.groupingBy(CourseSchedule::getOfferingId));

        // 已选 offering_id 集合 + 已选课程的所有时间段(用于冲突检测)
        Set<Integer> enrolledOfferingIds = new HashSet<>(
                enrollmentMapper.findActiveOfferingIdsByStudentSemester(studentId, semId));
        List<CourseSchedule> mySchedules = scheduleMapper.findByStudentAndSemester(studentId, semId);

        List<AvailableCourseResponse> list = new ArrayList<>(offerings.size());
        for (CourseOffering off : offerings) {
            Course c = coursesById.get(off.getCourseId());
            Teacher t = teachersById.get(off.getTeacherId());
            List<CourseSchedule> mine = schedulesByOffering.getOrDefault(off.getOfferingId(), Collections.emptyList());

            AvailableCourseResponse item = new AvailableCourseResponse();
            item.setOfferingId(off.getOfferingId());
            item.setCourseId(off.getCourseId());
            item.setCourseName(c == null ? null : c.getCourseName());
            item.setCredits(c == null ? null : c.getCredits());
            item.setCourseType(c == null ? null : c.getCourseType());
            item.setTeacherName(t == null ? null : t.getName());
            item.setClassSection(off.getClassSection());
            item.setCapacity(off.getCapacity());
            item.setCurrentCount(off.getCurrentCount());
            item.setSchedules(mine.stream().map(this::toScheduleItem).toList());

            boolean enrolled = enrolledOfferingIds.contains(off.getOfferingId());
            item.setIsEnrolled(enrolled);
            // 已选则不需冲突标记;未选才检查与已有课表的冲突
            item.setHasConflict(!enrolled && ScheduleConflictChecker.anyConflict(mine, mySchedules));

            list.add(item);
        }

        return PageResponse.of(total, page, pageSize, list);
    }

    // ---------- stu-3 ----------

    @Override
    public AvailableCourseResponse getCourseDetail(Integer offeringId) {
        UserContext.requireRole(ROLE);
        String studentId = currentStudent().getStudentId();

        CourseOffering off = offeringMapper.findById(offeringId);
        if (off == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        Course course = courseMapper.findById(off.getCourseId());
        Teacher teacher = teacherMapper.findById(off.getTeacherId());
        List<CourseSchedule> schedules = scheduleMapper.findByOfferingId(offeringId);

        Enrollment existing = enrollmentMapper.findByStudentAndOffering(studentId, offeringId);
        boolean enrolled = existing != null && "selected".equals(existing.getStatus());

        AvailableCourseResponse resp = new AvailableCourseResponse();
        resp.setOfferingId(off.getOfferingId());
        resp.setCourseId(off.getCourseId());
        resp.setCourseName(course == null ? null : course.getCourseName());
        resp.setCredits(course == null ? null : course.getCredits());
        resp.setCourseType(course == null ? null : course.getCourseType());
        resp.setTeacherName(teacher == null ? null : teacher.getName());
        resp.setClassSection(off.getClassSection());
        resp.setCapacity(off.getCapacity());
        resp.setCurrentCount(off.getCurrentCount());
        resp.setSchedules(schedules.stream().map(this::toScheduleItem).toList());
        resp.setIsEnrolled(enrolled);
        // hasConflict 不在详情里计算,留 null,Jackson NON_NULL 会剔除
        return resp;
    }

    // ---------- stu-4 ----------

    /**
     * 选课。
     *
     * 业务校验顺序(对应接口文档 4001~4005):
     *   1. 学期处于 'enrolling' 阶段           → 否则 4001
     *   2. offering 存在                        → 否则 9002
     *   3. 学生未选过此 offering(任何 status)→ 否则 4002
     *   4. 时间不与已选课冲突                   → 否则 4004
     *   5. 选完后总学分不超本学期上限           → 否则 4005
     *   6. INSERT enrollment + 原子 +1 容量    → 失败 4003
     *
     * 并发策略:第 6 步用 SQL 条件 UPDATE 原子更新,容量满时影响行数 = 0 触发回滚。
     * 兜底:enrollment 表 UK(student_id, offering_id) 捕获 DuplicateKeyException 转 4002。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer enrollCourse(Integer offeringId) {
        UserContext.requireRole(ROLE);
        if (offeringId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        String studentId = currentStudent().getStudentId();

        // 步骤 2:offering 存在
        CourseOffering offering = offeringMapper.findById(offeringId);
        if (offering == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 步骤 1:学期阶段
        Semester semester = semesterMapper.findById(offering.getSemesterId());
        if (semester == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        if (!"enrolling".equals(semester.getPhase())) {
            throw new BusinessException(ResultCode.ENROLL_NOT_ENROLL_PHASE);
        }

        // 步骤 3:已选过(任何 status 都拒绝,UK 不区分 dropped)
        Enrollment existing = enrollmentMapper.findByStudentAndOffering(studentId, offeringId);
        if (existing != null) {
            throw new BusinessException(ResultCode.ENROLL_DUPLICATE);
        }

        // 步骤 4:时间冲突
        List<CourseSchedule> candidate = scheduleMapper.findByOfferingId(offeringId);
        List<CourseSchedule> mine = scheduleMapper.findByStudentAndSemester(studentId, offering.getSemesterId());
        if (ScheduleConflictChecker.anyConflict(candidate, mine)) {
            throw new BusinessException(ResultCode.ENROLL_TIME_CONFLICT);
        }

        // 步骤 5:学分上限
        Course course = courseMapper.findById(offering.getCourseId());
        if (course == null || course.getCredits() == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        BigDecimal currentSum = enrollmentMapper.sumCreditsByStudentSemester(studentId, offering.getSemesterId());
        if (currentSum == null) {
            currentSum = BigDecimal.ZERO;
        }
        if (currentSum.add(course.getCredits()).compareTo(maxCreditsPerSemester) > 0) {
            throw new BusinessException(ResultCode.ENROLL_OVER_CREDITS);
        }

        // 重修判定:历史上完成过同 course_id 的课程
        int completedCount = enrollmentMapper.countCompletedByStudentCourse(studentId, offering.getCourseId());
        boolean isRetake = completedCount > 0;

        // 步骤 6a:写 enrollment(UK 兜底防同人并发)
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setOfferingId(offeringId);
        enrollment.setIsRetake(isRetake ? 1 : 0);
        enrollment.setStatus("selected");
        try {
            enrollmentMapper.insert(enrollment);
        } catch (DuplicateKeyException e) {
            // 极端并发:步骤 3 检查到此 INSERT 之间另一请求抢先写入
            throw new BusinessException(ResultCode.ENROLL_DUPLICATE);
        }

        // 步骤 6b:原子 +1。这一步是真并发关键。
        int updated = offeringMapper.increaseCountIfAvailable(offeringId);
        if (updated != 1) {
            // 容量已满 → 抛业务异常,事务回滚,enrollment INSERT 自动撤销
            throw new BusinessException(ResultCode.ENROLL_FULL);
        }

        return enrollment.getEnrollmentId();
    }

    // ---------- stu-5 ----------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dropEnrollment(Integer enrollmentId) {
        UserContext.requireRole(ROLE);
        String studentId = currentStudent().getStudentId();

        Enrollment enrollment = enrollmentMapper.findById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        if (!studentId.equals(enrollment.getStudentId())) {
            throw new BusinessException(ResultCode.ENROLL_NOT_OWNER);
        }
        if (!"selected".equals(enrollment.getStatus())) {
            throw new BusinessException(ResultCode.ENROLL_CANNOT_DROP);
        }

        // 通过 offering 反查 semester.phase
        CourseOffering offering = offeringMapper.findById(enrollment.getOfferingId());
        if (offering == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        Semester semester = semesterMapper.findById(offering.getSemesterId());
        if (semester == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        if (!"enrolling".equals(semester.getPhase())) {
            throw new BusinessException(ResultCode.ENROLL_NOT_DROP_PHASE);
        }

        int updated = enrollmentMapper.updateStatus(enrollmentId, "dropped", studentId);
        if (updated != 1) {
            // 应该是不可能(我们已经查过了),但兜底
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        offeringMapper.decreaseCount(offering.getOfferingId());
    }

    // ---------- stu-6 ----------

    @Override
    public List<ScheduleEntry> getMySchedule(Integer semesterId) {
        UserContext.requireRole(ROLE);
        String studentId = currentStudent().getStudentId();
        Integer semId = (semesterId != null) ? semesterId : currentSemesterId();

        List<CourseSchedule> schedules = scheduleMapper.findByStudentAndSemester(studentId, semId);
        if (schedules.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Integer> offeringIds = schedules.stream().map(CourseSchedule::getOfferingId).collect(Collectors.toSet());
        List<CourseOffering> offerings = offeringMapper.findByIds(offeringIds);
        Map<Integer, CourseOffering> offeringById = offerings.stream()
                .collect(Collectors.toMap(CourseOffering::getOfferingId, o -> o));

        Set<String> courseIds = offerings.stream().map(CourseOffering::getCourseId).collect(Collectors.toSet());
        Set<String> teacherIds = offerings.stream().map(CourseOffering::getTeacherId).collect(Collectors.toSet());
        Map<String, Course> coursesById = courseMapper.findByIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getCourseId, c -> c));
        Map<String, Teacher> teachersById = teacherMapper.findByIds(teacherIds).stream()
                .collect(Collectors.toMap(Teacher::getTeacherId, t -> t));

        List<ScheduleEntry> result = new ArrayList<>(schedules.size());
        for (CourseSchedule s : schedules) {
            CourseOffering off = offeringById.get(s.getOfferingId());
            Course c = (off == null) ? null : coursesById.get(off.getCourseId());
            Teacher t = (off == null) ? null : teachersById.get(off.getTeacherId());

            ScheduleEntry entry = new ScheduleEntry();
            entry.setOfferingId(s.getOfferingId());
            entry.setCourseName(c == null ? null : c.getCourseName());
            entry.setTeacherName(t == null ? null : t.getName());
            entry.setClassroom(s.getClassroom());
            entry.setDayOfWeek(s.getDayOfWeek());
            entry.setStartSection(s.getStartSection());
            entry.setEndSection(s.getEndSection());
            entry.setStartWeek(s.getStartWeek());
            entry.setEndWeek(s.getEndWeek());
            result.add(entry);
        }
        return result;
    }

    // ---------- stu-7 ----------

    @Override
    public MyGradesResponse getMyGrades(Integer semesterId) {
        UserContext.requireRole(ROLE);
        Student student = currentStudent();

        MyGradesResponse resp = new MyGradesResponse();
        resp.setTotalCredits(student.getTotalCredits());
        resp.setGpa(student.getGpa());

        List<Grade> grades = gradeMapper.findAuditedByStudent(student.getStudentId(), semesterId);
        if (grades.isEmpty()) {
            resp.setSemesters(Collections.emptyList());
            return resp;
        }

        // 链式 batch:grade -> enrollment -> offering -> (course, semester)
        Set<Integer> enrollmentIds = grades.stream().map(Grade::getEnrollmentId).collect(Collectors.toSet());
        Map<Integer, Enrollment> enrollmentById = enrollmentMapper.findByIds(enrollmentIds).stream()
                .collect(Collectors.toMap(Enrollment::getEnrollmentId, e -> e));

        Set<Integer> offeringIds = enrollmentById.values().stream()
                .map(Enrollment::getOfferingId).collect(Collectors.toSet());
        Map<Integer, CourseOffering> offeringById = offeringMapper.findByIds(offeringIds).stream()
                .collect(Collectors.toMap(CourseOffering::getOfferingId, o -> o));

        Set<String> courseIds = offeringById.values().stream()
                .map(CourseOffering::getCourseId).collect(Collectors.toSet());
        Map<String, Course> coursesById = courseMapper.findByIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getCourseId, c -> c));

        Set<Integer> semesterIds = offeringById.values().stream()
                .map(CourseOffering::getSemesterId).collect(Collectors.toSet());
        Map<Integer, Semester> semesterById = semesterMapper.findByIds(semesterIds).stream()
                .collect(Collectors.toMap(Semester::getSemesterId, s -> s));

        // 按学期分组,LinkedHashMap 保留出现顺序
        Map<Integer, List<CourseGrade>> coursesBySemester = new LinkedHashMap<>();
        Map<Integer, BigDecimal[]> gpaSums = new LinkedHashMap<>(); // [credits*gpa 累加, credits 累加]

        for (Grade g : grades) {
            Enrollment e = enrollmentById.get(g.getEnrollmentId());
            if (e == null) continue;
            CourseOffering off = offeringById.get(e.getOfferingId());
            if (off == null) continue;
            Course c = coursesById.get(off.getCourseId());
            if (c == null) continue;

            CourseGrade cg = new CourseGrade();
            cg.setCourseName(c.getCourseName());
            cg.setCredits(c.getCredits());
            cg.setCourseType(c.getCourseType());
            cg.setRegularScore(g.getRegularScore());
            cg.setExamScore(g.getExamScore());
            cg.setTotalScore(g.getTotalScore());
            cg.setGpa(g.getGpa());
            cg.setIsRetake(e.getIsRetake() != null && e.getIsRetake() == 1);
            cg.setStatus(g.getStatus());

            int semId = off.getSemesterId();
            coursesBySemester.computeIfAbsent(semId, k -> new ArrayList<>()).add(cg);

            // 学期 GPA 累加:仅及格(>=60)且有 gpa 的科目计入,跟 student.gpa 维护规则一致
            if (g.getTotalScore() != null && g.getTotalScore().compareTo(MIN_PASS) >= 0
                    && g.getGpa() != null && c.getCredits() != null) {
                BigDecimal[] sums = gpaSums.computeIfAbsent(semId,
                        k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                sums[0] = sums[0].add(c.getCredits().multiply(g.getGpa()));
                sums[1] = sums[1].add(c.getCredits());
            }
        }

        List<SemesterGrades> semesters = new ArrayList<>(coursesBySemester.size());
        for (Map.Entry<Integer, List<CourseGrade>> entry : coursesBySemester.entrySet()) {
            Integer semId = entry.getKey();
            Semester sem = semesterById.get(semId);
            BigDecimal[] sums = gpaSums.get(semId);
            BigDecimal semGpa = null;
            if (sums != null && sums[1].compareTo(BigDecimal.ZERO) > 0) {
                semGpa = sums[0].divide(sums[1], 2, RoundingMode.HALF_UP);
            }

            SemesterGrades sg = new SemesterGrades();
            sg.setSemesterId(semId);
            sg.setSemesterName(sem == null ? null : sem.getSemesterName());
            sg.setSemesterGpa(semGpa);
            sg.setCourses(entry.getValue());
            semesters.add(sg);
        }
        // 按 semesterId 倒序(新学期在前),也可以按 start_date 排,这里用 id 简化
        semesters.sort(Comparator.comparing(SemesterGrades::getSemesterId).reversed());
        resp.setSemesters(semesters);
        return resp;
    }

    // ---------- 内部 helper ----------

    /** 取当前登录的 student 实体。userId → student 反查,缺失抛 SYSTEM_ERROR。 */
    private Student currentStudent() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        Student s = studentMapper.findByUserId(userId);
        if (s == null) {
            // role=student 但 student 表没数据 — 数据完整性问题
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return s;
    }

    /** 当前学期 ID。没有 is_current=1 的学期视为系统配置错误。 */
    private Integer currentSemesterId() {
        Semester current = semesterMapper.findCurrent();
        if (current == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return current.getSemesterId();
    }

    private ScheduleItem toScheduleItem(CourseSchedule s) {
        ScheduleItem item = new ScheduleItem();
        item.setDayOfWeek(s.getDayOfWeek());
        item.setStartSection(s.getStartSection());
        item.setEndSection(s.getEndSection());
        item.setStartWeek(s.getStartWeek());
        item.setEndWeek(s.getEndWeek());
        item.setClassroom(s.getClassroom());
        return item;
    }
}
