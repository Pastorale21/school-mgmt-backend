package com.school.mgmt.service;

import com.school.mgmt.dto.admin.AdminGpaRuleVO;
import com.school.mgmt.dto.admin.GpaRuleCreateDTO;
import com.school.mgmt.dto.admin.GpaRuleUpdateDTO;

import java.util.List;

public interface AdminGpaRuleService {

    /** GR1 列表,按 min_score ASC 排序。 */
    List<AdminGpaRuleVO> list();

    /**
     * GR2 新增。
     * 错误码:
     *   GPA_RULE_RANGE_INVALID(6003)        min ≥ max
     *   GPA_RULE_RANGE_OVERLAP(6002)        与现有规则重叠
     *   GPA_RULE_RANGE_GAP(6001)            合并后未覆盖 [0, 100]
     *
     * 写库 + 事务提交后自动 refresh GpaRuleCache。
     * @return 新生成的 rule_id
     */
    Integer create(GpaRuleCreateDTO dto);

    /**
     * GR3 修改(整段替换)。
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)
     *   GPA_RULE_RANGE_INVALID(6003)
     *   GPA_RULE_RANGE_OVERLAP(6002)
     *   GPA_RULE_RANGE_GAP(6001)
     */
    void update(Integer ruleId, GpaRuleUpdateDTO dto);

    /**
     * GR4 删除。
     * 错误码:
     *   RESOURCE_NOT_FOUND(9002)
     *   GPA_RULE_RANGE_GAP(6001)            删后会造成缝隙
     */
    void delete(Integer ruleId);

    /**
     * 缓存快照(从 GpaRuleCache 当前内存状态读),与 list() 区分:
     *   list() 直接查 DB,反映"DB 现状"
     *   cacheSnapshot() 读 cache,反映"应用层缓存状态"
     * 正常状态下二者一致;不一致即"DB 改了但 cache 未刷新",可触发手动 refresh。
     */
    List<AdminGpaRuleVO> cacheSnapshot();
}
