package com.school.mgmt.dto.admin;

import java.math.BigDecimal;
import java.util.List;

/**
 * adm-O1 列表项 / O2 创建后回查的 VO。schedules 在 Service 层组装(IN 一查防 N+1)。
 */
public class AdminOfferingVO {

    private Integer    offeringId;
    private String     courseId;
    private String     courseName;
    private BigDecimal credits;
    private String     courseType;
    private String     teacherId;
    private String     teacherName;
    private Integer    semesterId;
    private String     semesterName;
    private String     semesterPhase;
    private Integer    classSection;
    private Integer    capacity;
    private Integer    currentCount;
    private List<AdminScheduleVO> schedules;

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

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public String getSemesterPhase() { return semesterPhase; }
    public void setSemesterPhase(String semesterPhase) { this.semesterPhase = semesterPhase; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }

    public List<AdminScheduleVO> getSchedules() { return schedules; }
    public void setSchedules(List<AdminScheduleVO> schedules) { this.schedules = schedules; }
}
