package com.school.mgmt.dto.admin;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * adm-C4 修改课程。决策 D:不允许改 course_id,即使 JSON 里传了 course_id 也静默忽略
 * (此 DTO 不暴露 courseId 字段,Jackson 默认 lenient 把未知字段丢掉)。
 */
public class CourseUpdateDTO {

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
