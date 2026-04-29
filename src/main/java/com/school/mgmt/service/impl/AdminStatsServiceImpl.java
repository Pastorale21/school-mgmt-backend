package com.school.mgmt.service.impl;

import com.school.mgmt.dto.stats.CoursePopularityVO;
import com.school.mgmt.dto.stats.DeptGpaRankingVO;
import com.school.mgmt.dto.stats.GpaBucketVO;
import com.school.mgmt.dto.stats.GpaDistributionVO;
import com.school.mgmt.dto.stats.StatsOverviewVO;
import com.school.mgmt.mapper.AdminStatsMapper;
import com.school.mgmt.service.AdminStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4b-4 admin stats:全只读,聚合跨业务域 SQL,Service 层算 ratio / 补全空桶。
 */
@Service
public class AdminStatsServiceImpl implements AdminStatsService {

    /** A3 GPA 分桶模板(按 ECharts 分布图常用 5 段)。Service 补全 0 计数桶。 */
    private static final Map<String, BigDecimal[]> GPA_BUCKETS = new LinkedHashMap<>();
    static {
        GPA_BUCKETS.put("[3.7, 4.0]", new BigDecimal[]{new BigDecimal("3.70"), new BigDecimal("4.00")});
        GPA_BUCKETS.put("[3.0, 3.7)", new BigDecimal[]{new BigDecimal("3.00"), new BigDecimal("3.70")});
        GPA_BUCKETS.put("[2.0, 3.0)", new BigDecimal[]{new BigDecimal("2.00"), new BigDecimal("3.00")});
        GPA_BUCKETS.put("[1.0, 2.0)", new BigDecimal[]{new BigDecimal("1.00"), new BigDecimal("2.00")});
        GPA_BUCKETS.put("[0.0, 1.0)", new BigDecimal[]{new BigDecimal("0.00"), new BigDecimal("1.00")});
    }

    @Autowired
    private AdminStatsMapper mapper;

    @Override
    public StatsOverviewVO overview(Integer semesterId) {
        Integer sid = resolveSemester(semesterId);
        StatsOverviewVO vo = new StatsOverviewVO();
        vo.setStudentTotal(mapper.countStudent());
        vo.setTeacherTotal(mapper.countTeacher());
        vo.setCourseTotal(mapper.countCourse());
        if (sid != null) {
            vo.setOfferingTotal(mapper.countOfferingBySemester(sid));
            vo.setEnrollmentTotal(mapper.countActiveEnrollmentBySemester(sid));
            vo.setAuditedGradeTotal(mapper.countAuditedGradeBySemester(sid));
            vo.setCurrentSemesterName(mapper.findSemesterName(sid));
        } else {
            vo.setOfferingTotal(0L);
            vo.setEnrollmentTotal(0L);
            vo.setAuditedGradeTotal(0L);
            vo.setCurrentSemesterName(null);
        }
        return vo;
    }

    @Override
    public GpaDistributionVO gpaDistribution() {
        List<GpaBucketVO> raw = mapper.gpaDistribution();
        Map<String, GpaBucketVO> byLabel = new LinkedHashMap<>();
        long total = 0;
        for (GpaBucketVO b : raw) {
            byLabel.put(b.getRangeLabel(), b);
            total += b.getStudentCount();
        }
        // 补全 5 个桶,DB 端可能少桶
        java.util.List<GpaBucketVO> buckets = new java.util.ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> e : GPA_BUCKETS.entrySet()) {
            String label = e.getKey();
            BigDecimal[] bounds = e.getValue();
            GpaBucketVO existing = byLabel.get(label);
            long count = existing != null ? existing.getStudentCount() : 0L;
            BigDecimal ratio = total == 0 ? BigDecimal.ZERO :
                    BigDecimal.valueOf(count).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
            buckets.add(new GpaBucketVO(label, bounds[0], bounds[1], count, ratio));
        }
        GpaDistributionVO vo = new GpaDistributionVO();
        vo.setTotalStudents(total);
        vo.setBuckets(buckets);
        return vo;
    }

    @Override
    public List<DeptGpaRankingVO> deptGpaRanking() {
        return mapper.deptGpaRanking();
    }

    @Override
    public List<CoursePopularityVO> coursePopularity(Integer semesterId, Integer top) {
        Integer sid = resolveSemester(semesterId);
        if (sid == null) return List.of();
        int t = (top == null || top < 1) ? 10 : top;
        if (t > 50) t = 50;

        List<CoursePopularityVO> rows = mapper.coursePopularity(sid, t);
        for (CoursePopularityVO r : rows) {
            long enr = r.getEnrollTotal() == null ? 0 : r.getEnrollTotal();
            long cap = r.getCapacityTotal() == null ? 0 : r.getCapacityTotal();
            BigDecimal fillRate = cap == 0 ? BigDecimal.ZERO :
                    BigDecimal.valueOf(enr).divide(BigDecimal.valueOf(cap), 4, RoundingMode.HALF_UP);
            r.setFillRate(fillRate);
        }
        return rows;
    }

    /** 入参 null 时落到当前学期;无当前学期返 null,调用方按需 fallback。 */
    private Integer resolveSemester(Integer semesterId) {
        if (semesterId != null) return semesterId;
        return mapper.findCurrentSemesterId();
    }
}
