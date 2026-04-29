package com.school.mgmt.dto.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * adm-S2 新建学期。phase 默认 not_started、is_current 默认 0,本接口不接受这两个字段
 * (它们由 S5 / S4 单独切换)。
 */
public class SemesterCreateDTO {

    @NotBlank(message = "semester_name 不能为空")
    @Size(max = 32, message = "semester_name 长度不能超过 32")
    private String semesterName;

    @NotNull(message = "start_date 不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "end_date 不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
