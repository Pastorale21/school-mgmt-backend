package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.dto.admin.AdminCourseVO;
import com.school.mgmt.dto.admin.CourseCreateDTO;
import com.school.mgmt.dto.admin.CourseUpdateDTO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.entity.Course;
import com.school.mgmt.mapper.AdminCourseMapper;
import com.school.mgmt.service.AdminCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * adm-C1~C5 课程 CRUD。
 *
 * 决策落地:
 *   - 决策 C:权重校验 BigDecimal.compareTo(BigDecimal.ONE),不用 == / equals
 *   - 决策 D:course_id admin 自传,不自动生成;C4 不允许改 course_id(DTO 不暴露)
 *   - 决策 G:删除引用检查走专属 3012,不用通用 9003
 */
@Service
public class AdminCourseServiceImpl implements AdminCourseService {

    @Autowired
    private AdminCourseMapper mapper;

    @Override
    public PageResponse<AdminCourseVO> list(Integer deptId, String courseType, String keyword,
                                            Integer page, Integer pageSize) {
        int p  = (page == null || page < 1) ? 1 : page;
        int ps = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        if (ps > 100) ps = 100;

        String type = blankToNull(courseType);
        String kw   = blankToNull(keyword);

        long total = mapper.countList(deptId, type, kw);
        if (total == 0) {
            return PageResponse.of(0L, p, ps, Collections.emptyList());
        }
        int offset = (p - 1) * ps;
        List<AdminCourseVO> list = mapper.findList(deptId, type, kw, offset, ps);
        return PageResponse.of(total, p, ps, list);
    }

    @Override
    public AdminCourseVO detail(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        AdminCourseVO vo = mapper.findVOById(courseId);
        if (vo == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        return vo;
    }

    @Override
    @Transactional
    public void create(CourseCreateDTO dto) {
        validateWeights(dto.getRegularWeight(), dto.getExamWeight());
        if (mapper.countDept(dto.getDeptId()) == 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "dept_id 不存在");
        }
        if (mapper.countById(dto.getCourseId()) > 0) {
            throw new BusinessException(ResultCode.COURSE_ID_EXISTS);
        }
        Course c = new Course();
        c.setCourseId(dto.getCourseId().trim());
        c.setDeptId(dto.getDeptId());
        c.setCourseName(dto.getCourseName().trim());
        c.setCredits(dto.getCredits());
        c.setHours(dto.getHours());
        c.setCourseType(dto.getCourseType());
        c.setRegularWeight(dto.getRegularWeight());
        c.setExamWeight(dto.getExamWeight());
        mapper.insert(c);
    }

    @Override
    @Transactional
    public void update(String courseId, CourseUpdateDTO dto) {
        if (courseId == null || courseId.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findVOById(courseId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        validateWeights(dto.getRegularWeight(), dto.getExamWeight());
        if (mapper.countDept(dto.getDeptId()) == 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "dept_id 不存在");
        }
        Course c = new Course();
        c.setCourseId(courseId);
        c.setDeptId(dto.getDeptId());
        c.setCourseName(dto.getCourseName().trim());
        c.setCredits(dto.getCredits());
        c.setHours(dto.getHours());
        c.setCourseType(dto.getCourseType());
        c.setRegularWeight(dto.getRegularWeight());
        c.setExamWeight(dto.getExamWeight());
        mapper.update(c);
    }

    @Override
    @Transactional
    public void delete(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findVOById(courseId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        long offeringCount = mapper.countOfferingsByCourseId(courseId);
        if (offeringCount > 0) {
            throw new BusinessException(ResultCode.COURSE_REFERENCED,
                    "课程已被 " + offeringCount + " 个开课引用,不可删除");
        }
        mapper.deleteById(courseId);
    }

    /** 决策 C:BigDecimal.compareTo,scale 不同也能正确比较 1.0 == 1.00 == 1。 */
    private static void validateWeights(BigDecimal regular, BigDecimal exam) {
        if (regular == null || exam == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID,
                    "regular_weight 和 exam_weight 不能为空");
        }
        if (regular.add(exam).compareTo(BigDecimal.ONE) != 0) {
            throw new BusinessException(ResultCode.COURSE_WEIGHT_INVALID,
                    "权重和必须等于 1.0,当前 " + regular + " + " + exam);
        }
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
