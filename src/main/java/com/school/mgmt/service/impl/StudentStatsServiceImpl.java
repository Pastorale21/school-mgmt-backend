package com.school.mgmt.service.impl;

import com.school.mgmt.common.BusinessException;
import com.school.mgmt.common.ResultCode;
import com.school.mgmt.context.UserContext;
import com.school.mgmt.dto.stats.CreditsBucketVO;
import com.school.mgmt.dto.stats.CreditsByTypeVO;
import com.school.mgmt.dto.stats.GpaTrendVO;
import com.school.mgmt.dto.stats.RankInMajorVO;
import com.school.mgmt.entity.Student;
import com.school.mgmt.mapper.MajorMapper;
import com.school.mgmt.mapper.StudentMapper;
import com.school.mgmt.mapper.StudentStatsMapper;
import com.school.mgmt.service.StudentStatsService;
import com.school.mgmt.entity.Major;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 4b-4 student stats。student_id 永远从 UserContext 取。
 */
@Service
public class StudentStatsServiceImpl implements StudentStatsService {

    private static final String ROLE = "student";

    @Autowired
    private StudentStatsMapper mapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private MajorMapper majorMapper;

    @Override
    public List<GpaTrendVO> gpaTrend() {
        UserContext.requireRole(ROLE);
        Student me = currentStudent();
        return mapper.gpaTrend(me.getStudentId());
    }

    @Override
    public CreditsByTypeVO creditsByType() {
        UserContext.requireRole(ROLE);
        Student me = currentStudent();

        List<CreditsBucketVO> raw = mapper.creditsByType(me.getStudentId());
        BigDecimal total = raw.stream()
                .map(b -> b.getCredits() == null ? BigDecimal.ZERO : b.getCredits())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CreditsBucketVO> buckets = new ArrayList<>();
        for (CreditsBucketVO b : raw) {
            BigDecimal cr = b.getCredits() == null ? BigDecimal.ZERO : b.getCredits();
            BigDecimal ratio = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                    cr.divide(total, 4, RoundingMode.HALF_UP);
            buckets.add(new CreditsBucketVO(b.getCourseType(), cr, ratio));
        }

        CreditsByTypeVO vo = new CreditsByTypeVO();
        vo.setTotalCredits(total);
        vo.setBuckets(buckets);
        return vo;
    }

    @Override
    public RankInMajorVO rankInMajor() {
        UserContext.requireRole(ROLE);
        Student me = currentStudent();

        RankInMajorVO row = mapper.rankInMajor(me.getStudentId());
        if (row != null) {
            // SQL 已经填了 student_id/name/major_id/major_name/my_gpa/my_rank/total_in_major
            // Service 层只补 percentile = (total - rank + 1) / total
            if (row.getRank() != null && row.getTotalInMajor() != null && row.getTotalInMajor() > 0) {
                long total = row.getTotalInMajor();
                int rank = row.getRank();
                BigDecimal percentile = BigDecimal.valueOf(total - rank + 1)
                        .divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
                row.setPercentile(percentile);
            }
            return row;
        }

        // 兜底:学生 gpa IS NULL → SQL 拿不到记录,这里查 student 基本信息但 gpa/rank/percentile 全 null
        RankInMajorVO fallback = new RankInMajorVO();
        fallback.setStudentId(me.getStudentId());
        fallback.setName(me.getName());
        fallback.setMajorId(me.getMajorId());
        Major m = majorMapper.findById(me.getMajorId());
        fallback.setMajorName(m == null ? null : m.getMajorName());
        // myGpa / rank / totalInMajor / percentile 全 null
        return fallback;
    }

    private Student currentStudent() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        Student s = studentMapper.findByUserId(userId);
        if (s == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return s;
    }
}
