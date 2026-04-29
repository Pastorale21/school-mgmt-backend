package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * adm-O6 改 schedule。所有字段必填(整段替换语义,简化校验)。
 */
public class ScheduleUpdateDTO {

    @NotNull
    @Min(value = 1) @Max(value = 7)
    private Integer dayOfWeek;

    @NotNull
    @Min(value = 1) @Max(value = 14)
    private Integer startSection;

    @NotNull
    @Min(value = 1) @Max(value = 14)
    private Integer endSection;

    @NotNull
    @Min(value = 1) @Max(value = 30)
    private Integer startWeek;

    @NotNull
    @Min(value = 1) @Max(value = 30)
    private Integer endWeek;

    @Size(max = 32)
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
