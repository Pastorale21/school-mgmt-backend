package com.school.mgmt.dto.admin;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 排课返回 VO。offeringId 用 @JsonIgnore 不输出 —— 它仅供 Service 层做 N+1 分组键,
 * 前端从外层 OfferingVO 知道归属。
 */
public class AdminScheduleVO {

    @JsonIgnore
    private Integer offeringId;

    private Integer scheduleId;
    private Integer dayOfWeek;
    private Integer startSection;
    private Integer endSection;
    private Integer startWeek;
    private Integer endWeek;
    private String  classroom;

    public Integer getOfferingId() { return offeringId; }
    public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

    public Integer getScheduleId() { return scheduleId; }
    public void setScheduleId(Integer scheduleId) { this.scheduleId = scheduleId; }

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
