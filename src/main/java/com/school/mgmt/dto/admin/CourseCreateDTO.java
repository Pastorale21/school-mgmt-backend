package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * adm-C3 新建课程。course_id 由 admin 自传(决策 D),不自动生成。
 *
 * 字段级注解只做基础格式;权重和 = 1.0 等业务校验在 Service 层(用 BigDecimal.compareTo)。
 */
public class CourseCreateDTO {

    @NotBlank(message = "course_id 不能为空")
    @Size(max = 20, message = "course_id 长度不能超过 20")
    private String courseId;

    @NotNull(message = "dept_id 不能为空")
    private Integer deptId;

    @NotBlank(message = "course_name 不能为空")
    @Size(max = 64, message = "course_name 长度不能超过 64")
    private String courseName;

    @NotNull(message = "credits 不能为空")
    @DecimalMin(value = "0.0", message = "credits 不能为负")
    private BigDecimal credits;

    @NotNull(message = "hours 不能为空")
    @Min(value = 0, message = "hours 不能为负")
    private Integer hours;

    @NotBlank(message = "course_type 不能为空")
    @Pattern(regexp = "^(required|elective|general|practical)$",
             message = "course_type 必须是 required/elective/general/practical")
    private String courseType;

    @NotNull(message = "regular_weight 不能为空")
    private BigDecimal regularWeight;

    @NotNull(message = "exam_weight 不能为空")
    private BigDecimal examWeight;

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public Integer getHours() { return hours; }
    public void setHours(Integer hours) { this.hours = hours; }

    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }

    public BigDecimal getRegularWeight() { return regularWeight; }
    public void setRegularWeight(BigDecimal regularWeight) { this.regularWeight = regularWeight; }

    public BigDecimal getExamWeight() { return examWeight; }
    public void setExamWeight(BigDecimal examWeight) { this.examWeight = examWeight; }
}
