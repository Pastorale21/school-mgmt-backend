package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.MajorVO;
import com.school.mgmt.entity.Major;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface AdminMajorMapper {

    long countList(@Param("deptId") Integer deptId,
                   @Param("keyword") String keyword);

    List<MajorVO> findList(@Param("deptId") Integer deptId,
                           @Param("keyword") String keyword,
                           @Param("offset") int offset,
                           @Param("pageSize") int pageSize);

    MajorVO findVOById(@Param("majorId") Integer majorId);

    /** (dept_id, major_name) 命名空间唯一(同院系下不可重名,跨院系可重名)。 */
    long countByDeptAndName(@Param("deptId") Integer deptId,
                            @Param("majorName") String majorName);

    long countByDeptAndNameExcludingId(@Param("deptId") Integer deptId,
                                       @Param("majorName") String majorName,
                                       @Param("excludeMajorId") Integer excludeMajorId);

    /** dept 是否存在 —— create/update 校验外键有效性。 */
    long countDept(@Param("deptId") Integer deptId);

    /** 删除前检查:major 仅被 student 引用。Map key 是列别名。 */
    Map<String, Object> countReferences(@Param("majorId") Integer majorId);

    int insert(Major major);

    int update(Major major);

    int deleteById(@Param("majorId") Integer majorId);
}
