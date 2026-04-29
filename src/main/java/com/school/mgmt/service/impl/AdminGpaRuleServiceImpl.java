package com.school.mgmt.service.impl;

import com.school.mgmt.cache.GpaRuleCache;
import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.dto.admin.AdminGpaRuleVO;
import com.school.mgmt.dto.admin.GpaRuleCreateDTO;
import com.school.mgmt.dto.admin.GpaRuleUpdateDTO;
import com.school.mgmt.entity.GpaRule;
import com.school.mgmt.mapper.AdminGpaRuleMapper;
import com.school.mgmt.service.AdminGpaRuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * adm-GR1~GR4 GPA 规则 CRUD。
 *
 * 决策落地:
 *   - 决策 1 半开区间 [min, max),与 Java GpaRuleCache + sql/04 算法严格对齐
 *   - 决策 2 严格闭合校验:validateRuleSetClosure 公共方法,GR2/3/4 都先模拟集再校验
 *   - 决策 3 写库前校验"模拟生效后规则集",失败抛错不写库
 *   - 决策 4 GR4 删除若造成缝隙,直接拒绝(不允许任何会让覆盖断裂的删除)
 *   - 决策 5 缓存刷新时机 = 事务 afterCommit,通过 TransactionSynchronizationManager 注册回调
 *   - 决策 6 保留 AdminController 的手动 refresh-cache 接口作兜底
 *   - 决策 7 不做"引用检查":grade.gpa 是已固化的具体值,改 gpa_rule 只影响未来录入
 */
@Service
public class AdminGpaRuleServiceImpl implements AdminGpaRuleService {

    private static final Logger log = LoggerFactory.getLogger(AdminGpaRuleServiceImpl.class);

    private static final BigDecimal SCORE_FLOOR = new BigDecimal("0.00");
    private static final BigDecimal SCORE_CEIL  = new BigDecimal("100.00");

    @Autowired
    private AdminGpaRuleMapper mapper;

    @Autowired
    private GpaRuleCache gpaRuleCache;

    // ===== GR1 =====

    @Override
    public List<AdminGpaRuleVO> list() {
        return mapper.findAllSortedAsc().stream().map(this::toVO).toList();
    }

    // ===== GR2 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer create(GpaRuleCreateDTO dto) {
        assertSelfRange(dto.getMinScore(), dto.getMaxScore());

        // 模拟集 = 现有所有 + 这条新规则,排序后跑闭合校验
        List<GpaRule> simulated = mapper.selectAll();
        GpaRule fresh = new GpaRule();
        fresh.setMinScore(dto.getMinScore());
        fresh.setMaxScore(dto.getMaxScore());
        fresh.setGpa(dto.getGpa());
        simulated.add(fresh);
        validateRuleSetClosure(simulated);

        mapper.insert(fresh);
        refreshCacheAfterCommit();
        return fresh.getRuleId();
    }

    // ===== GR3 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Integer ruleId, GpaRuleUpdateDTO dto) {
        if (ruleId == null) throw new BusinessException(ResultCode.PARAM_INVALID);
        if (mapper.countById(ruleId) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        assertSelfRange(dto.getMinScore(), dto.getMaxScore());

        // 模拟集 = 现有所有 - 旧那条 + 替换后那条
        List<GpaRule> simulated = mapper.selectAll();
        simulated.removeIf(r -> r.getRuleId().equals(ruleId));
        GpaRule replaced = new GpaRule();
        replaced.setRuleId(ruleId);
        replaced.setMinScore(dto.getMinScore());
        replaced.setMaxScore(dto.getMaxScore());
        replaced.setGpa(dto.getGpa());
        simulated.add(replaced);
        validateRuleSetClosure(simulated);

        mapper.update(replaced);
        refreshCacheAfterCommit();
    }

    // ===== GR4 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer ruleId) {
        if (ruleId == null) throw new BusinessException(ResultCode.PARAM_INVALID);
        if (mapper.countById(ruleId) == 0) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        List<GpaRule> simulated = mapper.selectAll();
        simulated.removeIf(r -> r.getRuleId().equals(ruleId));

        // 决策 4:任何造成缝隙的删除都拒绝。简单调用 closure 校验即可。
        // 唯一的特例是规则集变成空 —— closure 校验会报"规则集为空" 6001。
        validateRuleSetClosure(simulated);

        mapper.deleteById(ruleId);
        refreshCacheAfterCommit();
    }

    // ===== Cache Snapshot(从 GpaRuleCache 当前内存读)=====

    @Override
    public List<AdminGpaRuleVO> cacheSnapshot() {
        // GpaRuleCache 暴露的 API 只有 calc/refresh/size,没有 dump。
        // 这里通过反射读 volatile 引用拿快照 —— 仅供运维 / 答辩演示用。
        // 不动 GpaRuleCache 本身,符合 "不要改 GpaRuleCache" 的硬约束。
        try {
            Field f = GpaRuleCache.class.getDeclaredField("rulesSortedDesc");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<GpaRule> snap = (List<GpaRule>) f.get(gpaRuleCache);
            // ASC 排序输出(snap 是 DESC,反转一下)
            return snap.stream()
                    .sorted(Comparator.comparing(GpaRule::getMinScore))
                    .map(this::toVO)
                    .toList();
        } catch (Exception e) {
            log.warn("反射读 GpaRuleCache 失败,降级返回空", e);
            return new ArrayList<>();
        }
    }

    // ===== 公共校验 =====

    /** 单条字段跨字段校验:min < max。 */
    private static void assertSelfRange(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.compareTo(max) >= 0) {
            throw new BusinessException(ResultCode.GPA_RULE_RANGE_INVALID,
                    "min_score 必须 < max_score:[" + min + ", " + max + ")");
        }
    }

    /**
     * 决策 2:规则集合并后必须严格覆盖 [0, 100],无缝隙、无重叠。
     * 调用方传任意顺序的 list,本方法内部排序后校验。
     */
    private static void validateRuleSetClosure(List<GpaRule> rules) {
        if (rules.isEmpty()) {
            throw new BusinessException(ResultCode.GPA_RULE_RANGE_GAP, "规则集为空");
        }
        List<GpaRule> sorted = rules.stream()
                .sorted(Comparator.comparing(GpaRule::getMinScore))
                .toList();

        // 起点必须 0
        if (sorted.get(0).getMinScore().compareTo(SCORE_FLOOR) != 0) {
            throw new BusinessException(ResultCode.GPA_RULE_RANGE_GAP,
                    "起点应为 0,实际起点 " + sorted.get(0).getMinScore());
        }

        // 相邻必须严格衔接 prev.max == next.min
        for (int i = 0; i < sorted.size() - 1; i++) {
            BigDecimal prevMax = sorted.get(i).getMaxScore();
            BigDecimal nextMin = sorted.get(i + 1).getMinScore();
            int cmp = prevMax.compareTo(nextMin);
            if (cmp > 0) {
                throw new BusinessException(ResultCode.GPA_RULE_RANGE_OVERLAP,
                        String.format("第 %d 条 max=%s 与第 %d 条 min=%s 重叠",
                                i + 1, prevMax, i + 2, nextMin));
            }
            if (cmp < 0) {
                throw new BusinessException(ResultCode.GPA_RULE_RANGE_GAP,
                        String.format("第 %d 条 max=%s 与第 %d 条 min=%s 之间存在缝隙",
                                i + 1, prevMax, i + 2, nextMin));
            }
        }

        // 终点必须 ≥ 100(允许越界含 100,如现行 [90, 100.01))
        BigDecimal lastMax = sorted.get(sorted.size() - 1).getMaxScore();
        if (lastMax.compareTo(SCORE_CEIL) < 0) {
            throw new BusinessException(ResultCode.GPA_RULE_RANGE_GAP,
                    "终点应至少为 100,实际终点 " + lastMax);
        }
    }

    /**
     * 决策 5:在事务 afterCommit 后刷新缓存。
     *   - DB 已成功 commit 才刷
     *   - 失败回滚则不刷
     *   - 刷新本身的异常吞掉(已 commit,业务结果不该被影响)
     */
    private void refreshCacheAfterCommit() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            try {
                                gpaRuleCache.refresh();
                                log.info("GpaRuleCache 已在 afterCommit 自动刷新");
                            } catch (Exception ex) {
                                log.error("GpaRuleCache afterCommit refresh 失败", ex);
                            }
                        }
                    });
        } else {
            // 兜底:无事务上下文(理论上 @Transactional 方法不会走到这)
            log.warn("无 active 事务,直接 refresh GpaRuleCache");
            gpaRuleCache.refresh();
        }
    }

    private AdminGpaRuleVO toVO(GpaRule r) {
        return new AdminGpaRuleVO(r.getRuleId(), r.getMinScore(), r.getMaxScore(), r.getGpa());
    }
}
