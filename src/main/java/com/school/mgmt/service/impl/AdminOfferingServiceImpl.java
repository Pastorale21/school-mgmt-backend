package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.dto.admin.AdminOfferingVO;
import com.school.mgmt.dto.admin.AdminScheduleVO;
import com.school.mgmt.dto.admin.OfferingCreateDTO;
import com.school.mgmt.dto.admin.OfferingUpdateDTO;
import com.school.mgmt.dto.admin.ScheduleCreateDTO;
import com.school.mgmt.dto.admin.ScheduleUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.entity.CourseOffering;
import com.school.mgmt.entity.CourseSchedule;
import com.school.mgmt.mapper.AdminOfferingMapper;
import com.school.mgmt.mapper.AdminScheduleMapper;
import com.school.mgmt.service.AdminOfferingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * adm-O1~O7 开课 + 排课。
 *
 * 决策落地:
 *   A:phase × 操作 矩阵,assertPhaseAllows() 统一卡位
 *   B:时间冲突走 SQL 区间相交(AdminScheduleMapper.findTeacher/Classroom Conflict)
 *   C:adm-O2 Java 内部互斥扫一遍,再查全库
 *   D:adm-O3 改 capacity 必须 ≥ current_count
 *   E:adm-O4 删除事务 = 显式 DELETE schedule → DELETE offering(不依赖 DB ON DELETE CASCADE)
 *   F:adm-O3 不改 course_id / semester_id(DTO 不暴露)
 *   G:UK 冲突 = 3001
 */
@Service
public class AdminOfferingServiceImpl implements AdminOfferingService {

    /** phase × 操作 矩阵的操作枚举。 */
    private enum Op {
        CREATE, UPDATE_CAPACITY, UPDATE_OTHER, DELETE, SCHEDULE_MUTATE
    }

    @Autowired
    private AdminOfferingMapper offeringMapper;

    @Autowired
    private AdminScheduleMapper scheduleMapper;

    // ===== O1 列表 =====

    @Override
    public PageResponse<AdminOfferingVO> list(Integer semesterId, String courseId, String teacherId,
                                              String keyword, Integer page, Integer pageSize) {
        int p  = (page == null || page < 1) ? 1 : page;
        int ps = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        if (ps > 100) ps = 100;

        String cId = blankToNull(courseId);
        String tId = blankToNull(teacherId);
        String kw  = blankToNull(keyword);

        long total = offeringMapper.countList(semesterId, cId, tId, kw);
        if (total == 0) {
            return PageResponse.of(0L, p, ps, Collections.emptyList());
        }
        int offset = (p - 1) * ps;
        List<AdminOfferingVO> rows = offeringMapper.findList(semesterId, cId, tId, kw, offset, ps);

        // 防 N+1:一条 IN 查询拿所有 schedule,Java 分组后回填到 rows
        attachSchedules(rows);

        return PageResponse.of(total, p, ps, rows);
    }

    private void attachSchedules(List<AdminOfferingVO> rows) {
        if (rows.isEmpty()) return;
        List<Integer> ids = rows.stream().map(AdminOfferingVO::getOfferingId).toList();
        List<AdminScheduleVO> all = scheduleMapper.findByOfferingIds(ids);
        Map<Integer, List<AdminScheduleVO>> grouped = all.stream()
                .collect(Collectors.groupingBy(AdminScheduleVO::getOfferingId));
        rows.forEach(vo -> vo.setSchedules(grouped.getOrDefault(vo.getOfferingId(), List.of())));
    }

    // ===== O2 新增 =====

    @Override
    @Transactional
    public Integer create(OfferingCreateDTO dto) {
        // 步骤 1:semester 存在 + phase 校验
        if (offeringMapper.countSemester(dto.getSemesterId()) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND, "学期不存在");
        }
        String phase = offeringMapper.findSemesterPhase(dto.getSemesterId());
        assertPhaseAllows(phase, Op.CREATE);

        // 步骤 2:course / teacher 存在
        if (offeringMapper.countCourse(dto.getCourseId()) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND, "课程不存在");
        }
        if (offeringMapper.countTeacher(dto.getTeacherId()) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND, "教师不存在");
        }

        // 步骤 3:schedule 字段跨字段校验(非空 + range 已由注解校验,这里查 start ≤ end)
        for (int i = 0; i < dto.getSchedules().size(); i++) {
            assertScheduleRange(dto.getSchedules().get(i), i + 1);
        }

        // 步骤 4:Java 内部互斥(决策 C)
        assertInternalMutex(dto.getSchedules());

        // 步骤 5:UK 预查
        if (offeringMapper.countByUk(dto.getCourseId(), dto.getSemesterId(), dto.getClassSection()) > 0) {
            throw new BusinessException(ResultCode.OFFERING_EXISTS);
        }

        // 步骤 6/7:对每段 schedule,查全库教师/教室冲突
        for (ScheduleCreateDTO s : dto.getSchedules()) {
            assertNoTeacherConflict(dto.getSemesterId(), dto.getTeacherId(), s, null, null);
            assertNoClassroomConflict(dto.getSemesterId(), s.getClassroom(), s, null, null);
        }

        // 步骤 8:写 offering + schedules
        CourseOffering off = new CourseOffering();
        off.setCourseId(dto.getCourseId());
        off.setTeacherId(dto.getTeacherId());
        off.setSemesterId(dto.getSemesterId());
        off.setClassSection(dto.getClassSection());
        off.setCapacity(dto.getCapacity());
        off.setCurrentCount(0);
        offeringMapper.insert(off);
        Integer offeringId = off.getOfferingId();

        List<CourseSchedule> entities = new ArrayList<>();
        for (ScheduleCreateDTO s : dto.getSchedules()) {
            entities.add(toEntity(s, offeringId));
        }
        scheduleMapper.batchInsert(entities);

        return offeringId;
    }

    // ===== O3 改 =====

    @Override
    @Transactional
    public void update(Integer offeringId, OfferingUpdateDTO dto) {
        if (offeringId == null) throw new BusinessException(ResultCode.PARAM_INVALID);
        CourseOffering existing = offeringMapper.findById(offeringId);
        if (existing == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        boolean touchOther = dto.getTeacherId() != null || dto.getClassSection() != null;
        boolean touchCap   = dto.getCapacity() != null;
        if (!touchOther && !touchCap) {
            return; // 啥都没传,无操作
        }

        String phase = offeringMapper.findSemesterPhase(existing.getSemesterId());
        Op op = touchOther ? Op.UPDATE_OTHER : Op.UPDATE_CAPACITY;
        assertPhaseAllows(phase, op);

        // 准备新值(没传的保留原值)
        String newTeacherId = dto.getTeacherId() != null ? dto.getTeacherId() : existing.getTeacherId();
        Integer newSection = dto.getClassSection() != null ? dto.getClassSection() : existing.getClassSection();
        Integer newCapacity = dto.getCapacity() != null ? dto.getCapacity() : existing.getCapacity();

        // teacher 必须存在
        if (dto.getTeacherId() != null) {
            if (offeringMapper.countTeacher(newTeacherId) == 0) {
                throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND, "教师不存在");
            }
        }

        // capacity ≥ current_count(决策 D)
        if (touchCap && newCapacity < existing.getCurrentCount()) {
            throw new BusinessException(ResultCode.OFFERING_CAPACITY_BELOW_ENROLLED,
                    "容量不能小于已选人数(当前已选 " + existing.getCurrentCount() + " 人)");
        }

        // class_section 改了 → 重查 UK
        if (dto.getClassSection() != null && !Objects.equals(newSection, existing.getClassSection())) {
            if (offeringMapper.countByUkExcludingId(existing.getCourseId(), existing.getSemesterId(),
                    newSection, offeringId) > 0) {
                throw new BusinessException(ResultCode.OFFERING_EXISTS);
            }
        }

        // teacher 改了 → 对该 offering 现有所有 schedule 用新 teacher 重跑教师冲突(决策 F 末尾)
        if (dto.getTeacherId() != null && !Objects.equals(newTeacherId, existing.getTeacherId())) {
            List<AdminScheduleVO> own = scheduleMapper.findByOfferingId(offeringId);
            for (AdminScheduleVO s : own) {
                Integer hit = scheduleMapper.findTeacherConflict(existing.getSemesterId(), newTeacherId,
                        s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                        s.getStartWeek(), s.getEndWeek(),
                        offeringId, null);
                if (hit != null) {
                    throw new BusinessException(ResultCode.TEACHER_TIME_CONFLICT,
                            "新教师在该时间段已有冲突排课(schedule_id=" + hit + ")");
                }
            }
        }

        CourseOffering toUpdate = new CourseOffering();
        toUpdate.setOfferingId(offeringId);
        toUpdate.setTeacherId(newTeacherId);
        toUpdate.setClassSection(newSection);
        toUpdate.setCapacity(newCapacity);
        offeringMapper.update(toUpdate);
    }

    // ===== O4 删 =====

    @Override
    @Transactional
    public void delete(Integer offeringId) {
        if (offeringId == null) throw new BusinessException(ResultCode.PARAM_INVALID);
        CourseOffering existing = offeringMapper.findById(offeringId);
        if (existing == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        String phase = offeringMapper.findSemesterPhase(existing.getSemesterId());
        assertPhaseAllows(phase, Op.DELETE);

        long enrollCount = offeringMapper.countActiveEnrollments(offeringId);
        if (enrollCount > 0) {
            throw new BusinessException(ResultCode.OFFERING_HAS_ENROLLMENTS,
                    "开课已被 " + enrollCount + " 名学生选课,不可删除");
        }

        // 决策 E:显式两步,不靠 DB CASCADE(虽然 schema 上有 ON DELETE CASCADE 作 backstop)
        scheduleMapper.deleteByOfferingId(offeringId);
        offeringMapper.deleteById(offeringId);
    }

    // ===== O5 加 schedule =====

    @Override
    @Transactional
    public Integer addSchedule(Integer offeringId, ScheduleCreateDTO dto) {
        CourseOffering off = offeringMapper.findById(offeringId);
        if (off == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        String phase = offeringMapper.findSemesterPhase(off.getSemesterId());
        assertPhaseAllows(phase, Op.SCHEDULE_MUTATE);
        assertScheduleRange(dto, 1);

        // 内部冲突:跟该 offering 已有 schedule 互查
        // (同 offering 同教师必查教师冲突,同教室才查教室冲突)
        List<AdminScheduleVO> own = scheduleMapper.findByOfferingId(offeringId);
        for (AdminScheduleVO ex : own) {
            if (overlaps(dto.getDayOfWeek(), dto.getStartSection(), dto.getEndSection(),
                         dto.getStartWeek(), dto.getEndWeek(),
                         ex.getDayOfWeek(), ex.getStartSection(), ex.getEndSection(),
                         ex.getStartWeek(), ex.getEndWeek())) {
                throw new BusinessException(ResultCode.TEACHER_TIME_CONFLICT,
                        "与该开课现有 schedule_id=" + ex.getScheduleId() + " 时间冲突");
            }
        }

        // 全库教师 / 教室冲突
        assertNoTeacherConflict(off.getSemesterId(), off.getTeacherId(), dto, offeringId, null);
        assertNoClassroomConflict(off.getSemesterId(), dto.getClassroom(), dto, offeringId, null);

        CourseSchedule e = toEntity(dto, offeringId);
        scheduleMapper.insert(e);
        return e.getScheduleId();
    }

    // ===== O6 改 schedule =====

    @Override
    @Transactional
    public void updateSchedule(Integer scheduleId, ScheduleUpdateDTO dto) {
        CourseSchedule existing = scheduleMapper.findById(scheduleId);
        if (existing == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        CourseOffering off = offeringMapper.findById(existing.getOfferingId());
        if (off == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        String phase = offeringMapper.findSemesterPhase(off.getSemesterId());
        assertPhaseAllows(phase, Op.SCHEDULE_MUTATE);

        if (dto.getStartSection() > dto.getEndSection()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "start_section > end_section");
        }
        if (dto.getStartWeek() > dto.getEndWeek()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "start_week > end_week");
        }

        // 内部冲突(排除自己 schedule_id)
        List<AdminScheduleVO> own = scheduleMapper.findByOfferingId(off.getOfferingId());
        for (AdminScheduleVO ex : own) {
            if (Objects.equals(ex.getScheduleId(), scheduleId)) continue;
            if (overlaps(dto.getDayOfWeek(), dto.getStartSection(), dto.getEndSection(),
                         dto.getStartWeek(), dto.getEndWeek(),
                         ex.getDayOfWeek(), ex.getStartSection(), ex.getEndSection(),
                         ex.getStartWeek(), ex.getEndWeek())) {
                throw new BusinessException(ResultCode.TEACHER_TIME_CONFLICT,
                        "与该开课其他 schedule_id=" + ex.getScheduleId() + " 时间冲突");
            }
        }

        // 全库冲突(排除自己 schedule_id)
        Integer hitT = scheduleMapper.findTeacherConflict(off.getSemesterId(), off.getTeacherId(),
                dto.getDayOfWeek(), dto.getStartSection(), dto.getEndSection(),
                dto.getStartWeek(), dto.getEndWeek(),
                null, scheduleId);
        if (hitT != null) {
            throw new BusinessException(ResultCode.TEACHER_TIME_CONFLICT,
                    "教师在该时间段已有冲突 schedule_id=" + hitT);
        }
        if (dto.getClassroom() != null && !dto.getClassroom().isBlank()) {
            Integer hitR = scheduleMapper.findClassroomConflict(off.getSemesterId(), dto.getClassroom(),
                    dto.getDayOfWeek(), dto.getStartSection(), dto.getEndSection(),
                    dto.getStartWeek(), dto.getEndWeek(),
                    null, scheduleId);
            if (hitR != null) {
                throw new BusinessException(ResultCode.CLASSROOM_TIME_CONFLICT,
                        "教室 " + dto.getClassroom() + " 在该时间段已被 schedule_id=" + hitR + " 占用");
            }
        }

        existing.setDayOfWeek(dto.getDayOfWeek());
        existing.setStartSection(dto.getStartSection());
        existing.setEndSection(dto.getEndSection());
        existing.setStartWeek(dto.getStartWeek());
        existing.setEndWeek(dto.getEndWeek());
        existing.setClassroom(blankToNull(dto.getClassroom()));
        scheduleMapper.update(existing);
    }

    // ===== O7 删 schedule =====

    @Override
    @Transactional
    public void deleteSchedule(Integer scheduleId) {
        CourseSchedule existing = scheduleMapper.findById(scheduleId);
        if (existing == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        CourseOffering off = offeringMapper.findById(existing.getOfferingId());
        if (off == null) throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);

        String phase = offeringMapper.findSemesterPhase(off.getSemesterId());
        assertPhaseAllows(phase, Op.SCHEDULE_MUTATE);

        scheduleMapper.deleteById(scheduleId);
        // 决策 H:不限制最后一条 schedule 删除,允许中间态
    }

    // ===== 工具方法 =====

    /** 决策 A:phase × 操作 矩阵。 */
    private static void assertPhaseAllows(String phase, Op op) {
        boolean ok = switch (op) {
            case UPDATE_CAPACITY -> "not_started".equals(phase) || "enrolling".equals(phase);
            default              -> "not_started".equals(phase);
        };
        if (!ok) {
            throw new BusinessException(ResultCode.OFFERING_PHASE_FORBIDDEN,
                    "当前学期阶段为 [" + phase + "],不允许此操作");
        }
    }

    private static void assertScheduleRange(ScheduleCreateDTO s, int idx) {
        if (s.getStartSection() > s.getEndSection()) {
            throw new BusinessException(ResultCode.PARAM_INVALID,
                    "schedules[" + idx + "] start_section > end_section");
        }
        if (s.getStartWeek() > s.getEndWeek()) {
            throw new BusinessException(ResultCode.PARAM_INVALID,
                    "schedules[" + idx + "] start_week > end_week");
        }
    }

    /** 决策 C:Java 层内部互斥扫描。同一 offering 同一教师必有冲突;同教室才查教室冲突。 */
    private static void assertInternalMutex(List<ScheduleCreateDTO> list) {
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                ScheduleCreateDTO a = list.get(i);
                ScheduleCreateDTO b = list.get(j);
                if (overlaps(a.getDayOfWeek(), a.getStartSection(), a.getEndSection(),
                             a.getStartWeek(), a.getEndWeek(),
                             b.getDayOfWeek(), b.getStartSection(), b.getEndSection(),
                             b.getStartWeek(), b.getEndWeek())) {
                    // 同一 offering = 同一 teacher,所以一定算教师冲突
                    throw new BusinessException(ResultCode.TEACHER_TIME_CONFLICT,
                            "请求体内 schedules[" + (i + 1) + "] 与 schedules[" + (j + 1) + "] 时间冲突");
                }
            }
        }
    }

    /** 决策 B:三维区间相交单元算法,与 SQL findTeacher/Classroom Conflict 等价。 */
    private static boolean overlaps(int day1, int ss1, int es1, int wk_s1, int wk_e1,
                                    int day2, int ss2, int es2, int wk_s2, int wk_e2) {
        if (day1 != day2) return false;
        if (ss1 > es2 || es1 < ss2) return false;
        if (wk_s1 > wk_e2 || wk_e1 < wk_s2) return false;
        return true;
    }

    private void assertNoTeacherConflict(Integer semesterId, String teacherId,
                                         ScheduleCreateDTO s,
                                         Integer excludeOfferingId,
                                         Integer excludeScheduleId) {
        Integer hit = scheduleMapper.findTeacherConflict(semesterId, teacherId,
                s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                s.getStartWeek(), s.getEndWeek(),
                excludeOfferingId, excludeScheduleId);
        if (hit != null) {
            throw new BusinessException(ResultCode.TEACHER_TIME_CONFLICT,
                    "教师在该时间段已有冲突 schedule_id=" + hit);
        }
    }

    private void assertNoClassroomConflict(Integer semesterId, String classroom,
                                           ScheduleCreateDTO s,
                                           Integer excludeOfferingId,
                                           Integer excludeScheduleId) {
        if (classroom == null || classroom.isBlank()) return;
        Integer hit = scheduleMapper.findClassroomConflict(semesterId, classroom,
                s.getDayOfWeek(), s.getStartSection(), s.getEndSection(),
                s.getStartWeek(), s.getEndWeek(),
                excludeOfferingId, excludeScheduleId);
        if (hit != null) {
            throw new BusinessException(ResultCode.CLASSROOM_TIME_CONFLICT,
                    "教室 " + classroom + " 在该时间段已被 schedule_id=" + hit + " 占用");
        }
    }

    private static CourseSchedule toEntity(ScheduleCreateDTO s, Integer offeringId) {
        CourseSchedule e = new CourseSchedule();
        e.setOfferingId(offeringId);
        e.setDayOfWeek(s.getDayOfWeek());
        e.setStartSection(s.getStartSection());
        e.setEndSection(s.getEndSection());
        e.setStartWeek(s.getStartWeek());
        e.setEndWeek(s.getEndWeek());
        e.setClassroom(blankToNull(s.getClassroom()));
        return e;
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
