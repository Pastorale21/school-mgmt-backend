package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.dto.admin.DeptCreateDTO;
import com.school.mgmt.dto.admin.DeptQueryDTO;
import com.school.mgmt.dto.admin.DeptUpdateDTO;
import com.school.mgmt.dto.admin.DeptVO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.entity.Department;
import com.school.mgmt.mapper.AdminDepartmentMapper;
import com.school.mgmt.service.AdminDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * adm-D 院系 CRUD。
 *
 * 关键约束:
 *   - dept_name 全局唯一(应用层校验,schema 不加 UNIQUE 防止数据迁移风险)
 *   - 删除前 FK 引用检查(major / teacher / course),有引用则 9003
 *
 * 范式:删除流程的"3 个 count → 拼具体数字 msg"是 admin 模块的统一删除模板,
 * 后续 adm-S / adm-T 等接口照抄。
 */
@Service
public class AdminDepartmentServiceImpl implements AdminDepartmentService {

    @Autowired
    private AdminDepartmentMapper mapper;

    @Override
    public PageResponse<DeptVO> list(DeptQueryDTO query) {
        int page = (query.getPage() == null || query.getPage() < 1) ? 1 : query.getPage();
        int pageSize = (query.getPageSize() == null || query.getPageSize() < 1) ? 20 : query.getPageSize();
        if (pageSize > 100) pageSize = 100;

        String keyword = normalize(query.getKeyword());

        long total = mapper.countList(keyword);
        if (total == 0) {
            return PageResponse.of(0L, page, pageSize, Collections.emptyList());
        }
        int offset = (page - 1) * pageSize;
        List<DeptVO> list = mapper.findList(keyword, offset, pageSize);
        return PageResponse.of(total, page, pageSize, list);
    }

    @Override
    public DeptVO detail(Integer deptId) {
        if (deptId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        DeptVO vo = mapper.findVOById(deptId);
        if (vo == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        return vo;
    }

    @Override
    @Transactional
    public Integer create(DeptCreateDTO dto) {
        String name = dto.getDeptName().trim();
        if (mapper.countByName(name) > 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "院系名已存在");
        }
        Department d = new Department();
        d.setDeptName(name);
        mapper.insert(d);
        return d.getDeptId();
    }

    @Override
    @Transactional
    public void update(Integer deptId, DeptUpdateDTO dto) {
        if (deptId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findVOById(deptId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        String newName = dto.getDeptName().trim();
        if (mapper.countByNameExcludingId(newName, deptId) > 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "院系名已存在");
        }
        mapper.updateName(deptId, newName);
    }

    @Override
    @Transactional
    public void delete(Integer deptId) {
        if (deptId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findVOById(deptId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        Map<String, Object> refs = mapper.countReferences(deptId);
        long majorCnt   = numberOf(refs.get("major_count"));
        long teacherCnt = numberOf(refs.get("teacher_count"));
        long courseCnt  = numberOf(refs.get("course_count"));
        if (majorCnt + teacherCnt + courseCnt > 0) {
            String msg = String.format(
                    "该院系下还有 %d 个专业、%d 个教师、%d 门课程,请先迁移或删除",
                    majorCnt, teacherCnt, courseCnt);
            throw new BusinessException(ResultCode.OPERATION_CONFLICT, msg);
        }
        mapper.deleteById(deptId);
    }

    private static long numberOf(Object o) {
        return o == null ? 0L : ((Number) o).longValue();
    }

    private static String normalize(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
