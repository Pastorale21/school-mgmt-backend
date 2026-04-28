package com.school.mgmt.entity;

import java.time.LocalDate;

/**
 * 学期表实体。
 * phase: not_started / enrolling / teaching / grading / finished
 * isCurrent: 全表只能有一行=1
 */
public class Semester {

    private Integer semesterId;
    private String semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String phase;
    private Integer isCurrent;

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }

    public Integer getIsCurrent() { return isCurrent; }
    public void setIsCurrent(Integer isCurrent) { this.isCurrent = isCurrent; }
}
