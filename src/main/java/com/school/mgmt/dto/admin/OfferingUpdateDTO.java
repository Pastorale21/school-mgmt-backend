package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.Min;

/**
 * adm-O3 修改开课。
 *
 * 决策 F:允许改 teacher_id / class_section / capacity;course_id / semester_id 不改
 * (DTO 不暴露这两个字段,即使前端传了 Jackson 默认 lenient 会忽略)。
 *
 * 字段全部可空,只改传了的(部分更新)。
 *
 * 决策 A 关联:teacher / class_section 的修改只允许 not_started;capacity 在 not_started/enrolling 都行。
 * Service 据"是否有 teacher / class_section 字段非 null"判 operation。
 */
public class OfferingUpdateDTO {

    private String teacherId;

    @Min(value = 1, message = "class_section 必须 ≥ 1")
    private Integer classSection;

    @Min(value = 1, message = "capacity 必须 ≥ 1")
    private Integer capacity;

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
