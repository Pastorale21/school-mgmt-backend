package com.school.mgmt.entity;

/**
 * 开课表实体。currentCount 是冗余字段,选课/退课时由应用层维护。
 * 唯一键 (course_id, semester_id, class_section)。
 */
public class CourseOffering {

    private Integer offeringId;
    private String courseId;
    private String teacherId;
    private Integer semesterId;
    private Integer classSection;
    private Integer capacity;
    private Integer currentCount;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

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

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }
}
