package com.school.mgmt.mapper;

import com.school.mgmt.dto.admin.StudentProfileVO;
import com.school.mgmt.dto.admin.TeacherProfileVO;
import com.school.mgmt.dto.admin.UserListVO;
import com.school.mgmt.entity.Student;
import com.school.mgmt.entity.Teacher;
import com.school.mgmt.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理员视角的用户 CRUD,职责限定 admin 模块,与基础 UserMapper / StudentMapper / TeacherMapper
 * 拆分(基础 Mapper 给 auth/student/teacher 模块复用)。
 *
 * 包含 user / student / teacher 三表的 INSERT/UPDATE,因为 adm-U3/U4 需要跨表写。
 */
public interface AdminUserMapper {

    long countList(@Param("role") String role,
                   @Param("status") Integer status,
                   @Param("keyword") String keyword);

    List<UserListVO> findList(@Param("role") String role,
                              @Param("status") Integer status,
                              @Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("pageSize") int pageSize);

    User findUserById(@Param("userId") Integer userId);

    StudentProfileVO findStudentProfileByUserId(@Param("userId") Integer userId);

    TeacherProfileVO findTeacherProfileByUserId(@Param("userId") Integer userId);

    long countByUsername(@Param("username") String username);

    long countByStudentId(@Param("studentId") String studentId);

    long countByTeacherId(@Param("teacherId") String teacherId);

    long countMajor(@Param("majorId") Integer majorId);

    long countDept(@Param("deptId") Integer deptId);

    /** 写 user 表,useGeneratedKeys 把 user_id 回填到 user.userId。 */
    int insertUser(User user);

    /** 写 student 表(profile)。 */
    int insertStudent(Student student);

    /** 写 teacher 表(profile)。 */
    int insertTeacher(Teacher teacher);

    /** adm-U4 user 表部分更新 —— 只更新 email/phone(其他字段决策 D 不允许改)。*/
    int updateUserEmailPhone(@Param("userId") Integer userId,
                             @Param("email") String email,
                             @Param("phone") String phone);

    /**
     * adm-U4 student profile 部分更新。null 字段跳过,使用 MyBatis &lt;set&gt; + &lt;if&gt;。
     * 不更新 student_id / user_id / total_credits / gpa(决策 D 与冗余字段保护)。
     */
    int updateStudentProfile(@Param("userId") Integer userId,
                             @Param("name") String name,
                             @Param("gender") String gender,
                             @Param("enrollYear") Integer enrollYear,
                             @Param("majorId") Integer majorId,
                             @Param("className") String className);

    int updateTeacherProfile(@Param("userId") Integer userId,
                             @Param("name") String name,
                             @Param("deptId") Integer deptId,
                             @Param("title") String title);

    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    int updatePasswordHash(@Param("userId") Integer userId,
                           @Param("passwordHash") String passwordHash);
}
