package com.school.mgmt.mapper;

import com.school.mgmt.entity.GpaRule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理员视角的 GPA 规则 CRUD,与基础 GpaRuleMapper(只读 findAll)拆分。
 * 沿用 4b-1 / 4b-2 / 4b-3-① 的 admin mapper 拆分模式。
 */
public interface AdminGpaRuleMapper {

    /** 列表(本批不分页,GPA 规则总量小)。按 min_score ASC 排,从 0 分到 100 分。 */
    List<GpaRule> findAllSortedAsc();

    GpaRule findById(@Param("ruleId") Integer ruleId);

    /** 校验/模拟用 —— Service 层取所有现存规则做内存模拟。 */
    List<GpaRule> selectAll();

    int countById(@Param("ruleId") Integer ruleId);

    /** 插入并回填 ruleId。 */
    int insert(GpaRule rule);

    int update(GpaRule rule);

    int deleteById(@Param("ruleId") Integer ruleId);
}
