package com.school.mgmt.dto.admin;

import java.time.LocalDate;

/**
 * adm-S1 列表项。带 offering_count(子查询)。
 */
public class AdminSemesterVO {

    private Integer   semesterId;
    private String    semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String    phase;
    private Integer   isCurrent;
    private Integer   offeringCount;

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

    public Integer getOfferingCount() { return offeringCount; }
    public void setOfferingCount(Integer offeringCount) { this.offeringCount = offeringCount; }
}
