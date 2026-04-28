package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.dto.admin.MajorCreateDTO;
import com.school.mgmt.dto.admin.MajorQueryDTO;
import com.school.mgmt.dto.admin.MajorUpdateDTO;
import com.school.mgmt.dto.admin.MajorVO;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.entity.Major;
import com.school.mgmt.mapper.AdminMajorMapper;
import com.school.mgmt.service.AdminMajorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * adm-M 专业 CRUD。
 *
 * 关键约束:
 *   - (dept_id, major_name) 命名空间唯一(同院系下不重名,跨院系可重名)
 *   - dept_id 必须有效(create / update 都校验)
 *   - 删除前 FK 检查 student.major_id
 */
@Service
public class AdminMajorServiceImpl implements AdminMajorService {

    @Autowired
    private AdminMajorMapper mapper;

    @Override
    public PageResponse<MajorVO> list(MajorQueryDTO query) {
        int page = (query.getPage() == null || query.getPage() < 1) ? 1 : query.getPage();
        int pageSize = (query.getPageSize() == null || query.getPageSize() < 1) ? 20 : query.getPageSize();
        if (pageSize > 100) pageSize = 100;

        String keyword = normalize(query.getKeyword());

        long total = mapper.countList(query.getDeptId(), keyword);
        if (total == 0) {
            return PageResponse.of(0L, page, pageSize, Collections.emptyList());
        }
        int offset = (page - 1) * pageSize;
        List<MajorVO> list = mapper.findList(query.getDeptId(), keyword, offset, pageSize);
        return PageResponse.of(total, page, pageSize, list);
    }

    @Override
    public MajorVO detail(Integer majorId) {
        if (majorId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        MajorVO vo = mapper.findVOById(majorId);
        if (vo == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        return vo;
    }

    @Override
    @Transactional
    public Integer create(MajorCreateDTO dto) {
        if (mapper.countDept(dto.getDeptId()) == 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "院系不存在");
        }
        String name = dto.getMajorName().trim();
        if (mapper.countByDeptAndName(dto.getDeptId(), name) > 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "该院系下专业名已存在");
        }
        Major m = new Major();
        m.setDeptId(dto.getDeptId());
        m.setMajorName(name);
        m.setTotalCredits(dto.getTotalCredits());
        mapper.insert(m);
        return m.getMajorId();
    }

    @Override
    @Transactional
    public void update(Integer majorId, MajorUpdateDTO dto) {
        if (majorId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findVOById(majorId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        if (mapper.countDept(dto.getDeptId()) == 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "院系不存在");
        }
        String newName = dto.getMajorName().trim();
        if (mapper.countByDeptAndNameExcludingId(dto.getDeptId(), newName, majorId) > 0) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "该院系下专业名已存在");
        }
        Major m = new Major();
        m.setMajorId(majorId);
        m.setDeptId(dto.getDeptId());
        m.setMajorName(newName);
        m.setTotalCredits(dto.getTotalCredits());
        mapper.update(m);
    }

    @Override
    @Transactional
    public void delete(Integer majorId) {
        if (majorId == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        if (mapper.findVOById(majorId) == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        Map<String, Object> refs = mapper.countReferences(majorId);
        long studentCnt = numberOf(refs.get("student_count"));
        if (studentCnt > 0) {
            String msg = String.format(
                    "该专业下还有 %d 个学生,请先迁移或删除", studentCnt);
            throw new BusinessException(ResultCode.OPERATION_CONFLICT, msg);
        }
        mapper.deleteById(majorId);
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
