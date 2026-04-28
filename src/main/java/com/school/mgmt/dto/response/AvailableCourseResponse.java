package com.school.mgmt.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * 可选课列表单项 + 课程详情。stu-2 / stu-3 复用同一个 DTO。
 *
 * isEnrolled / hasConflict 在 stu-3 单条详情里 hasConflict 不计算,留 null,Jackson NON_NULL 会剔除。
 */
public class AvailableCourseResponse {

    private Integer offeringId;
    private String courseId;
    private String courseName;
    private BigDecimal credits;
    private String courseType;
    private String teacherName;
    private Integer classSection;
    private Integer capacity;
    private Integer currentCount;
    private List<ScheduleItem> schedules;
    private Boolean isEnrolled;
    private Boolean hasConflict;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }

    public List<ScheduleItem> getSchedules() { return schedules; }
    public void setSchedules(List<ScheduleItem> schedules) { this.schedules = schedules; }

    public Boolean getIsEnrolled() { return isEnrolled; }
    public void setIsEnrolled(Boolean isEnrolled) { this.isEnrolled = isEnrolled; }

    public Boolean getHasConflict() { return hasConflict; }
    public void setHasConflict(Boolean hasConflict) { this.hasConflict = hasConflict; }
}
