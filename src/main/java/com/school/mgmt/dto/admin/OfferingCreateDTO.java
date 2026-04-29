package com.school.mgmt.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * adm-O2 新增开课。schedules 至少 1 段,Service 还会校验内部互斥。
 */
public class OfferingCreateDTO {

    @NotBlank(message = "course_id 不能为空")
    private String courseId;

    @NotBlank(message = "teacher_id 不能为空")
    private String teacherId;

    @NotNull(message = "semester_id 不能为空")
    private Integer semesterId;

    @NotNull(message = "class_section 不能为空")
    @Min(value = 1, message = "class_section 必须 ≥ 1")
    private Integer classSection;

    @NotNull(message = "capacity 不能为空")
    @Min(value = 1, message = "capacity 必须 ≥ 1")
    private Integer capacity;

    @NotEmpty(message = "schedules 至少需要 1 段")
    @Valid
    private List<ScheduleCreateDTO> schedules;

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public List<ScheduleCreateDTO> getSchedules() { return schedules; }
    public void setSchedules(List<ScheduleCreateDTO> schedules) { this.schedules = schedules; }
}
