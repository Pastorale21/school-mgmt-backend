package com.school.mgmt.dto.teacher;

import java.util.List;

/**
 * tea-3 PUT /api/teacher/offerings/{offering_id}/grades 请求体顶层包装。
 * 不挂 jakarta.validation 注解,空/缺字段在 Service 显式校验,错误码统一 9001。
 */
public class GradeUpsertRequest {

    private List<GradeUpsertItem> grades;

    public List<GradeUpsertItem> getGrades() { return grades; }
    public void setGrades(List<GradeUpsertItem> grades) { this.grades = grades; }
}
