package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 单段排课。range 校验通过 jakarta validation,跨字段(start ≤ end)由 Service 校验。
 *
 * 字段范围与 schema CHECK 对齐:
 *   day_of_week 1-7
 *   start_section / end_section 1-14, end ≥ start
 *   start_week / end_week 1-30, end ≥ start
 */
public class ScheduleCreateDTO {

    @NotNull(message = "day_of_week 不能为空")
    @Min(value = 1, message = "day_of_week 必须 1-7")
    @Max(value = 7, message = "day_of_week 必须 1-7")
    private Integer dayOfWeek;

    @NotNull(message = "start_section 不能为空")
    @Min(value = 1) @Max(value = 14)
    private Integer startSection;

    @NotNull(message = "end_section 不能为空")
    @Min(value = 1) @Max(value = 14)
    private Integer endSection;

    @NotNull(message = "start_week 不能为空")
    @Min(value = 1) @Max(value = 30)
    private Integer startWeek;

    @NotNull(message = "end_week 不能为空")
    @Min(value = 1) @Max(value = 30)
    private Integer endWeek;

    @Size(max = 32, message = "classroom 长度不能超过 32")
    private String classroom;

    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getStartSection() { return startSection; }
    public void setStartSection(Integer startSection) { this.startSection = startSection; }

    public Integer getEndSection() { return endSection; }
    public void setEndSection(Integer endSection) { this.endSection = endSection; }

    public Integer getStartWeek() { return startWeek; }
    public void setStartWeek(Integer startWeek) { this.startWeek = startWeek; }

    public Integer getEndWeek() { return endWeek; }
    public void setEndWeek(Integer endWeek) { this.endWeek = endWeek; }

    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }
}
