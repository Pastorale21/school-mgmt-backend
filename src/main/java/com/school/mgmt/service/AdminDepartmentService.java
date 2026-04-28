package com.school.mgmt.service;

import com.school.mgmt.dto.admin.DeptCreateDTO;
import com.school.mgmt.dto.admin.DeptQueryDTO;
import com.school.mgmt.dto.admin.DeptUpdateDTO;
import com.school.mgmt.dto.admin.DeptVO;
import com.school.mgmt.dto.common.PageResponse;

public interface AdminDepartmentService {

    /** 列表(分页 + keyword 模糊搜)。每行带 major/teacher/course 三个统计。 */
    PageResponse<DeptVO> list(DeptQueryDTO query);

    /** 详情。同 VO 结构,带统计。资源不存在抛 9002。 */
    DeptVO detail(Integer deptId);

    /**
     * 新建。
     * 错误码:
     *   PARAM_INVALID(9001)  名称已存在
     * @return 新生成的 dept_id
     */
    Integer create(DeptCreateDTO dto);

    /**
     * 修改。
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)  id 不存在
     *   PARAM_INVALID(9001)       新名称被别的院系占用
     */
    void update(Integer deptId, DeptUpdateDTO dto);

    /**
     * 删除。
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)   id 不存在
     *   OPERATION_CONFLICT(9003)   有 major/teacher/course 引用,msg 含具体数字
     */
    void delete(Integer deptId);
}
