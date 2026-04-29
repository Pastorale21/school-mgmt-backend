package com.school.mgmt.dto.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * adm-S3 修改学期。phase / is_current 不在此处改 —— 走 S5 / S4。
 *
 * 决策:不限制"finished 学期不可改"——简化逻辑,业务保护放在更高层(开课/选课校验)。
 */
public class SemesterUpdateDTO {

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
