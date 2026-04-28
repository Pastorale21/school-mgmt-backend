package com.school.mgmt.controller;

import com.school.mgmt.common.Result;
import com.school.mgmt.dto.common.PageResponse;
import com.school.mgmt.dto.request.EnrollmentRequest;
import com.school.mgmt.dto.response.AvailableCourseResponse;
import com.school.mgmt.dto.response.EnrollmentResponse;
import com.school.mgmt.dto.response.MyGradesResponse;
import com.school.mgmt.dto.response.ScheduleEntry;
import com.school.mgmt.dto.response.StudentProfileResponse;
import com.school.mgmt.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学生模块 Controller。
 * 路径:/api/student/**,JwtInterceptor 拦截 → UserContext 写入 → Service 内 requireRole("student")。
 *
 * 所有 query 参数与文档保持 snake_case,通过 @RequestParam("xxx") 显式绑定到 camelCase Java 变量
 * (Spring 的 @RequestParam 默认按参数名匹配,不像 @RequestBody 走 Jackson 全局策略)。
 */
@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/profile")
    public Result<StudentProfileResponse> profile() {
        return Result.ok(studentService.getProfile());
    }

    @GetMapping("/courses/available")
    public Result<PageResponse<AvailableCourseResponse>> availableCourses(
            @RequestParam(value = "semester_id", required = false) Integer semesterId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "course_type", required = false) String courseType,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "page_size", required = false, defaultValue = "20") Integer pageSize
    ) {
        return Result.ok(studentService.listAvailableCourses(
                semesterId, keyword, courseType, page, pageSize));
    }

    @GetMapping("/courses/{offering_id}")
    public Result<AvailableCourseResponse> courseDetail(
            @PathVariable("offering_id") Integer offeringId
    ) {
        return Result.ok(studentService.getCourseDetail(offeringId));
    }

    /**
     * stu-4 选课。
     * 详见 StudentServiceImpl.enrollCourse 的业务校验顺序。
     */
    @PostMapping("/enrollments")
    public Result<EnrollmentResponse> enroll(@RequestBody @Valid EnrollmentRequest request) {
        Integer enrollmentId = studentService.enrollCourse(request.getOfferingId());
        EnrollmentResponse resp = new EnrollmentResponse();
        resp.setEnrollmentId(enrollmentId);
        return Result.ok(resp);
    }

    @DeleteMapping("/enrollments/{enrollment_id}")
    public Result<Void> dropEnrollment(
            @PathVariable("enrollment_id") Integer enrollmentId
    ) {
        studentService.dropEnrollment(enrollmentId);
        return Result.ok();
    }

    @GetMapping("/schedule")
    public Result<List<ScheduleEntry>> mySchedule(
            @RequestParam(value = "semester_id", required = false) Integer semesterId
    ) {
        return Result.ok(studentService.getMySchedule(semesterId));
    }

    @GetMapping("/grades")
    public Result<MyGradesResponse> myGrades(
            @RequestParam(value = "semester_id", required = false) Integer semesterId
    ) {
        return Result.ok(studentService.getMyGrades(semesterId));
    }
}
