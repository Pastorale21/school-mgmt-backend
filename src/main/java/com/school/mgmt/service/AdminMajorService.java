package com.school.mgmt.service;

import com.school.mgmt.dto.admin.MajorCreateDTO;
import com.school.mgmt.dto.admin.MajorQueryDTO;
import com.school.mgmt.dto.admin.MajorUpdateDTO;
import com.school.mgmt.dto.admin.MajorVO;
import com.school.mgmt.dto.common.PageResponse;

public interface AdminMajorService {

    PageResponse<MajorVO> list(MajorQueryDTO query);

    MajorVO detail(Integer majorId);

    /**
     * 错误码:
     *   PARAM_INVALID(9001)        dept_id 不存在,或同 dept_id 下专业名重复
     * @return 新生成的 major_id
     */
    Integer create(MajorCreateDTO dto);

    /**
     * 修改。允许改 dept_id,改 dept_id 时按"新 dept_id, major_name"重做唯一性校验。
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)   id 不存在
     *   PARAM_INVALID(9001)        新 dept_id 不存在 / (新 dept_id, name) 已被占用
     */
    void update(Integer majorId, MajorUpdateDTO dto);

    /**
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)   id 不存在
     *   OPERATION_CONFLICT(9003)   有 student 引用,msg 含具体数字
     */
    void delete(Integer majorId);
}
