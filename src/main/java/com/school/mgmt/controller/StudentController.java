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
 * student
 *
 * <p>学生端业务接口,7 接口:个人 profile / 可选课列表 / 课程详情 / 选课 / 退课 / 我的课表 / 我的成绩。
 * Service 层通过 UserContext 拿当前 student_id,前端不可越权传他人 ID。
 *
 * <p><b>权限要求:</b>仅学生
 * <p><b>错误码段:</b>4001-4008(选课段)
 *
 * @author school-mgmt
 * @since Step 3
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
