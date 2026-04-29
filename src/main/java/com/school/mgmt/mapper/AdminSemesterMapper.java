package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.AdminSemesterVO;
import com.school.mgmt.entity.Semester;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理员视角的学期 CRUD,与基础 SemesterMapper 拆分。
 * 含 setCurrent 的事务行锁支持。
 */
public interface AdminSemesterMapper {

    List<AdminSemesterVO> findAll();

    AdminSemesterVO findVOById(@Param("semesterId") Integer semesterId);

    Semester findById(@Param("semesterId") Integer semesterId);

    /** 名称是否已存在(S2)。trim 后比较由 Service 做。 */
    long countByName(@Param("semesterName") String semesterName);

    long countByNameExcludingId(@Param("semesterName") String semesterName,
                                @Param("excludeId") Integer excludeId);

    int insert(Semester semester);

    int update(Semester semester);

    /**
     * 设当前学期事务的第一步:锁住现任 is_current=1 的行(可能 0 行)。
     * SELECT ... FOR UPDATE 在 InnoDB 行锁,序列化并发设当前的请求。
     */
    Integer lockCurrentForUpdate();

    int clearCurrent();

    int setCurrent(@Param("semesterId") Integer semesterId);

    int updatePhase(@Param("semesterId") Integer semesterId,
                    @Param("phase") String phase);
}
