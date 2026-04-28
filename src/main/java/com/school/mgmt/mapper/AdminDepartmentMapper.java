package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.DeptVO;
import com.school.mgmt.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 管理员视角的院系 Mapper。与基础 DepartmentMapper(只有 findById)分开,
 * 沿用 TeacherGradeMapper / GradeMapper 的拆分模式 —— 基础 Mapper 给跨模块查询复用,
 * 这里专放 admin 模块独有的 CRUD。
 */
public interface AdminDepartmentMapper {

    long countList(@Param("keyword") String keyword);

    List<DeptVO> findList(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("pageSize") int pageSize);

    DeptVO findVOById(@Param("deptId") Integer deptId);

    /** 名称是否已存在(新增用)。*/
    long countByName(@Param("deptName") String deptName);

    /** 名称是否已被别人占用(修改用,排除自己)。*/
    long countByNameExcludingId(@Param("deptName") String deptName,
                                @Param("excludeDeptId") Integer excludeDeptId);

    /** 一次拿 3 个 FK 引用计数,Service 决定是否阻止删除。Map key 是列别名。 */
    Map<String, Object> countReferences(@Param("deptId") Integer deptId);

    /** 插入后 MyBatis 把生成的 dept_id 回填到 dept.deptId(useGeneratedKeys)。 */
    int insert(Department dept);

    int updateName(@Param("deptId") Integer deptId,
                   @Param("deptName") String deptName);

    int deleteById(@Param("deptId") Integer deptId);
}
