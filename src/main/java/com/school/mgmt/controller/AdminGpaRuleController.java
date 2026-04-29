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
 * admin - GPA rule
 *
 * <p>GPA 规则 CRUD,4 业务接口 + 1 调试端点:列表 / 新增 / 修改 / 删除 / cache-snapshot。
 * 严格<b>闭合校验</b>(模拟规则集 → 起点 0 + 相邻衔接 + 终点 ≥ 100);
 * 缓存<b>双重防御</b>:写库后 afterCommit 自动刷主路径 + {@link AdminController} 的
 * refresh-cache 手动兜底。<code>GET /cache-snapshot</code> 反射读 GpaRuleCache 内存,
 * 与 DB 现状对照,可一眼看出失同步。
 *
 * <p><b>权限要求:</b>仅管理员
 * <p><b>错误码段:</b>6001-6003(GPA 规则专属)
 *
 * @author school-mgmt
 * @since Step 4b-3-②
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
