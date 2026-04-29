package com.school.mgmt.dto.admin;

import java.util.List;

/**
 * adm-G2 总体响应:offering 摘要 + 整页 grade list + overall_status。
 *
 * overall_status:
 *   no_data         无任何 grade 行
 *   audited         全员 audited
 *   all_submitted   全员 submitted(待审)
 *   partial         其他混合状态
 */
public class AdminGradeDetailVO {

    private OfferingMeta offering;
    private String overallStatus;
    private List<AdminGradeRowVO> grades;

    public OfferingMeta getOffering() { return offering; }
    public void setOffering(OfferingMeta offering) { this.offering = offering; }

    public String getOverallStatus() { return overallStatus; }
    public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }

    public List<AdminGradeRowVO> getGrades() { return grades; }
    public void setGrades(List<AdminGradeRowVO> grades) { this.grades = grades; }

    /** offering 摘要内嵌类。前端能拿到 course/teacher/semester 名,无需再查 G1。 */
    public static class OfferingMeta {
        private Integer offeringId;
        private String  courseId;
        private String  courseName;
        private String  teacherId;
        private String  teacherName;
        private Integer semesterId;
        private String  semesterName;
        private Integer classSection;

        public Integer getOfferingId() { return offeringId; }
        public void setOfferingId(Integer offeringId) { this.offeringId = offeringId; }

        public String getCourseId() { return courseId; }
        public void setCourseId(String courseId) { this.courseId = courseId; }

        public String getCourseName() { return courseName; }
        public void setCourseName(String courseName) { this.courseName = courseName; }

        public String getTeacherId() { return teacherId; }
        public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

        public String getTeacherName() { return teacherName; }
        public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

        public Integer getSemesterId() { return semesterId; }
        public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

        public String getSemesterName() { return semesterName; }
        public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

        public Integer getClassSection() { return classSection; }
        public void setClassSection(Integer classSection) { this.classSection = classSection; }
    }
}
