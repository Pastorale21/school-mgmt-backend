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
 * admin - system
 *
 * <p>管理员系统级运维接口,目前 1 个接口:refresh-cache(GPA 缓存手动刷新兜底,
 * 与 admin - GPA rule 模块的 afterCommit 自动刷新形成主路径+兜底防御)。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>无业务错误码(只读 + cache refresh)
 *
 * @author school-mgmt
 * @since Step 4a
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
