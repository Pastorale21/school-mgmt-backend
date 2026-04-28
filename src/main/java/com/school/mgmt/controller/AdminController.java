package com.school.mgmt.controller;

import com.school.mgmt.cache.GpaRuleCache;
import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员模块。adm-* 接口都加在这里,类级 @RequiresRole(ADMIN) 统一管控。
 */
@RestController
@RequestMapping("/api/admin")
@RequiresRole(Role.ADMIN)
public class AdminController {

    @Autowired
    private GpaRuleCache gpaRuleCache;

    /**
     * 手动刷新 GPA 规则缓存。
     *
     * 适用场景:管理员通过其他工具直接改了 gpa_rule 表(目前 adm-GR 接口未实现),
     * 应用不会自动感知,需要手动触发刷新。
     *
     * TODO: adm-GR(GPA 规则增删改)实现后,在那些 Service 里自动调 cache.refresh(),
     *       这个接口作为兜底保留。
     */
    @PostMapping("/gpa-rules/refresh-cache")
    public Result<Map<String, Object>> refreshGpaRuleCache() {
        gpaRuleCache.refresh();
        Map<String, Object> data = new HashMap<>();
        data.put("rule_count", gpaRuleCache.size());
        return Result.ok(data);
    }
}
