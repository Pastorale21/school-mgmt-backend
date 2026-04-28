package com.school.mgmt.mapper;

import com.school.mgmt.entity.CourseOffering;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface CourseOfferingMapper {

    CourseOffering findById(Integer offeringId);

    List<CourseOffering> findByIds(@Param("ids") Collection<Integer> ids);

    /**
     * 可选课列表分页查询。
     * 参数:semesterId(必填)、keyword(模糊搜 course_name 或 teacher.name,可空)、courseType(可空)
     *      offset / pageSize 用于 LIMIT
     * 只 SELECT course_offering.* 字段(filter 用 JOIN,投影按实体)。
     */
    List<CourseOffering> findAvailable(
            @Param("semesterId") Integer semesterId,
            @Param("keyword") String keyword,
            @Param("courseType") String courseType,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize
    );

    long countAvailable(
            @Param("semesterId") Integer semesterId,
            @Param("keyword") String keyword,
            @Param("courseType") String courseType
    );

    int decreaseCount(@Param("offeringId") Integer offeringId);

    /**
     * 容量未满则 +1(原子操作,SQL 层 CAS)。
     * 返回 1 = 成功;返回 0 = offering 不存在 或 current_count >= capacity。
     * 这是 stu-4 选课防超卖的核心。
     */
    int increaseCountIfAvailable(@Param("offeringId") Integer offeringId);
}
