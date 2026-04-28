package com.school.mgmt.cache;

import com.school.mgmt.entity.GpaRule;
import com.school.mgmt.mapper.GpaRuleMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * GPA 规则内存缓存。启动时全量加载 gpa_rule 表,后续录成绩走纯内存查找。
 *
 * 并发模型:
 *   - rulesSortedDesc 用 volatile 保证引用更新对所有线程立即可见
 *   - refresh() synchronized,防止两个管理员同时调刷新引发竞态
 *   - 发布前用 Collections.unmodifiableList 包裹,杜绝外部污染
 *   - calc() 完全无锁,首行抓快照后只读遍历
 *
 * 排序与匹配策略:按 min_score 降序排,calc 时取首个 score >= rule.min_score 的规则。
 * 这种方式天然处理"最高一条 max_score=100 含端点"的边界,无需判 max_score。
 */
@Component
public class GpaRuleCache {

    private static final Logger log = LoggerFactory.getLogger(GpaRuleCache.class);

    @Autowired
    private GpaRuleMapper gpaRuleMapper;

    private volatile List<GpaRule> rulesSortedDesc = Collections.emptyList();

    @PostConstruct
    public void init() {
        refresh();
    }

    public synchronized void refresh() {
        List<GpaRule> fresh = gpaRuleMapper.findAll();
        if (fresh == null) {
            fresh = new ArrayList<>();
        }
        fresh.sort(Comparator.comparing(GpaRule::getMinScore).reversed());
        this.rulesSortedDesc = Collections.unmodifiableList(fresh);

        log.info("GpaRuleCache loaded {} rules:", fresh.size());
        for (GpaRule r : fresh) {
            log.info("  [{}, {}) -> {}", r.getMinScore(), r.getMaxScore(), r.getGpa());
        }
    }

    public BigDecimal calc(BigDecimal score) {
        if (score == null) {
            throw new IllegalArgumentException("score is null");
        }
        List<GpaRule> snap = this.rulesSortedDesc;
        for (GpaRule r : snap) {
            if (score.compareTo(r.getMinScore()) >= 0) {
                return r.getGpa();
            }
        }
        throw new IllegalStateException("No GPA rule matches score: " + score);
    }

    public int size() {
        return rulesSortedDesc.size();
    }
}
