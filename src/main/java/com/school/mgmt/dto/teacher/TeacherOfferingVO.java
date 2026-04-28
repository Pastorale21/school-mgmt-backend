package com.school.mgmt.dto.teacher;

import java.math.BigDecimal;
import java.util.List;

/**
 * tea-1 GET /api/teacher/offerings 单项响应。
 *
 * gradeStatus 枚举:
 *   not_started — 还没开始录(无选课人或无 grade 行)
 *   partial     — 部分录入(草稿/已提交/已审核任意混合,但未全部 submitted+)
 *   submitted   — 全员 submitted 或 audited(还未全部审核)
 *   audited     — 全员审核通过
 *
 * Java 字段小驼峰,JSON 经全局 SnakeCase 策略转 snake_case 输出。
 */
public class TeacherOfferingVO {

    private Integer offeringId;
    private String courseId;
    private String courseName;
    private Integer classSection;
    private BigDecimal credits;
    private Integer capacity;
    private Integer currentCount;
    private List<ScheduleItem> schedules;
    private String gradeStatus;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Integer getClassSection() { return classSection; }
    public void setClassSection(Integer classSection) { this.classSection = classSection; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }

    public List<ScheduleItem> getSchedules() { return schedules; }
    public void setSchedules(List<ScheduleItem> schedules) { this.schedules = schedules; }

    public String getGradeStatus() { return gradeStatus; }
    public void setGradeStatus(String gradeStatus) { this.gradeStatus = gradeStatus; }

    /**
     * 上课时间段。VO 内部静态类,跟教师域绑定;
     * 学生模块的 dto.response.ScheduleItem 是另一份独立结构,不互相依赖。
     */
    public static class ScheduleItem {
        private Integer dayOfWeek;
        private Integer startSection;
        private Integer endSection;
        private Integer startWeek;
        private Integer endWeek;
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
}
