package com.school.mgmt.dto.teacher;

import java.math.BigDecimal;

/**
 * tea-3 单条成绩录入项。
 * regularScore / examScore 都必填,缺任一即单条失败(校验在 Service)。
 * JSON 字段:enrollment_id / regular_score / exam_score(SnakeCase 全局策略)。
 */
public class GradeUpsertItem {

    private Integer enrollmentId;
    private BigDecimal regularScore;
    private BigDecimal examScore;

    public Integer getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

    public BigDecimal getRegularScore() { return regularScore; }
    public void setRegularScore(BigDecimal regularScore) { this.regularScore = regularScore; }

    public BigDecimal getExamScore() { return examScore; }
    public void setExamScore(BigDecimal examScore) { this.examScore = examScore; }
}
