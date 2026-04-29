package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.common.annotation.RequiresRole;
import com.school.mgmt.dto.admin.AdminGpaRuleVO;
import com.school.mgmt.dto.admin.GpaRuleCreateDTO;
import com.school.mgmt.dto.admin.GpaRuleUpdateDTO;
import com.school.mgmt.enums.Role;
import com.school.mgmt.service.AdminGpaRuleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * adm-GR1~GR4 GPA 规则 CRUD。
 *
 * 与 AdminController.refreshGpaRuleCache(POST /api/admin/gpa-rules/refresh-cache)的关系:
 *   主路径   GR2/3/4 写库 + 事务 afterCommit 自动刷新
 *   兜底     refresh-cache 手动触发(给"有人直接 SQL 改了 gpa_rule 表"的场景)
 *
 * 同时暴露 GET /cache-snapshot 反映"缓存当前状态",与 GET / 的"DB 现状"对照,可发现
 * 二者不一致的失同步场景(理论上不应出现)。
 */
@RestController
@RequestMapping("/api/admin/gpa-rules")
@RequiresRole(Role.ADMIN)
public class AdminGpaRuleController {

    @Autowired
    private AdminGpaRuleService service;

    /** GR1 列表(从 DB 直读,反映现状)。*/
    @GetMapping
    public Result<List<AdminGpaRuleVO>> list() {
        return Result.ok(service.list());
    }

    /** 调试 / 演示用:从 GpaRuleCache 当前内存快照读,不刷新。 */
    @GetMapping("/cache-snapshot")
    public Result<List<AdminGpaRuleVO>> cacheSnapshot() {
        return Result.ok(service.cacheSnapshot());
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody @Valid GpaRuleCreateDTO dto) {
        Integer id = service.create(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("rule_id", id);
        return Result.ok(data);
    }

    @PutMapping("/{rule_id}")
    public Result<Void> update(@PathVariable("rule_id") Integer ruleId,
                               @RequestBody @Valid GpaRuleUpdateDTO dto) {
        service.update(ruleId, dto);
        return Result.ok();
    }

    @DeleteMapping("/{rule_id}")
    public Result<Void> delete(@PathVariable("rule_id") Integer ruleId) {
        service.delete(ruleId);
        return Result.ok();
    }
}
