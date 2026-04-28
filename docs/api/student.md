# 学生模块 `/api/student`

> **设计思路**:学生只能操作自己的数据,所有接口的 `student_id` 从 token 解析,**不接受前端传**(防越权)。选课接口需做时间冲突 + 学分上限 + 容量校验,这是最容易出 bug 的地方。

## stu-1 查看个人信息

|项|内容|
|---|---|
|URL|`GET /api/student/profile`|
|权限|🔵|

**返回 data**

|字段|类型|说明|
|---|---|---|
|student_id|string|学号|
|name|string|姓名|
|gender|string|M / F|
|enroll_year|int|入学年份|
|class_name|string|班级|
|dept_name|string|院系|
|major_name|string|专业|
|total_credits|number|已获学分|
|gpa|number|当前 GPA|

---

## stu-2 查看可选课程列表

|项|内容|
|---|---|
|URL|`GET /api/student/courses/available`|
|权限|🔵|

**Query 参数**

|字段|类型|必填|说明|
|---|---|---|---|
|semester_id|int|否|默认当前学期|
|keyword|string|否|课程名/教师名模糊搜索|
|course_type|string|否|课程类型筛选|
|page|int|否|默认 1|
|page_size|int|否|默认 20|

**返回 data.list 单项**

|字段|类型|说明|
|---|---|---|
|offering_id|int|开课 ID,选课用此字段|
|course_id|string|课程编号|
|course_name|string|课程名|
|credits|number|学分|
|course_type|string|类型|
|teacher_name|string|任课教师|
|class_section|int|班次|
|capacity|int|容量|
|current_count|int|已选人数|
|schedules|array|上课时间列表(见下)|
|is_enrolled|boolean|当前学生是否已选|
|has_conflict|boolean|与已选课程是否冲突|

`schedules` 单项:

|字段|类型|说明|
|---|---|---|
|day_of_week|int|1–7|
|start_section|int|起始节|
|end_section|int|结束节|
|start_week|int|起始周|
|end_week|int|结束周|
|classroom|string|教室|

---

## stu-3 查看课程详情

|项|内容|
|---|---|
|URL|`GET /api/student/courses/{offering_id}`|
|权限|🔵|

**返回 data**:同 stu-2 单项,可额外补 `description`、`teacher_title` 等。

---

## stu-4 选课

|项|内容|
|---|---|
|URL|`POST /api/student/enrollments`|
|权限|🔵|

**请求体**

|字段|类型|必填|说明|
|---|---|---|---|
|offering_id|int|是|开课 ID|

**返回 data**

|字段|类型|说明|
|---|---|---|
|enrollment_id|int|选课记录 ID|

**业务校验顺序**

```
1. 学期处于"选课阶段"           → 否则 4001
2. 该开课存在且属于当前学期       → 否则 9002
3. 学生未选过此 offering          → 否则 4002
4. 容量未满 (current_count<capacity) → 否则 4003
5. 时间不与已选课冲突              → 否则 4004
6. 选完后总学分不超上限            → 否则 4005
7. 写入 enrollment,current_count+1(用事务+乐观锁/行锁)
```

**错误码**

|code|msg|
|---|---|
|4001|当前不在选课阶段|
|4002|已选过该课程|
|4003|课程容量已满|
|4004|与已选课程时间冲突|
|4005|超过本学期选课学分上限|

---

## stu-5 退课

|项|内容|
|---|---|
|URL|`DELETE /api/student/enrollments/{enrollment_id}`|
|权限|🔵|

**业务**:仅限 `status = selected` 且当前在选课/退课阶段。退课后:

- enrollment.status → `dropped`
- course_offering.current_count - 1

**错误码**

|code|msg|
|---|---|
|4006|当前不在退课阶段|
|4007|该选课记录不属于当前用户|
|4008|该课程不可退(已结课/已录成绩)|

---

## stu-6 查看我的课表

|项|内容|
|---|---|
|URL|`GET /api/student/schedule`|
|权限|🔵|

**Query 参数**

|字段|类型|必填|说明|
|---|---|---|---|
|semester_id|int|否|默认当前学期|

**返回 data**:数组,每项是一门已选课 + 时间段,结构同 stu-2 单项的 `course_name`、`teacher_name`、`schedules`。前端可拿来渲染周课表。

---

## stu-7 查看我的成绩

|项|内容|
|---|---|
|URL|`GET /api/student/grades`|
|权限|🔵|

**Query 参数**

|字段|类型|必填|说明|
|---|---|---|---|
|semester_id|int|否|不传返回全部学期|

**返回 data**

|字段|类型|说明|
|---|---|---|
|total_credits|number|已修总学分|
|gpa|number|总 GPA|
|semesters|array|按学期分组|

`semesters` 单项:

|字段|类型|说明|
|---|---|---|
|semester_id|int||
|semester_name|string||
|semester_gpa|number|当学期 GPA|
|courses|array|课程成绩列表|

`courses` 单项:

|字段|类型|说明|
|---|---|---|
|course_name|string||
|credits|number||
|course_type|string||
|regular_score|number|平时分,未录返回 null|
|exam_score|number|考试分,未录返回 null|
|total_score|number|总分|
|gpa|number|单科绩点|
|is_retake|boolean|是否重修|
|status|string|成绩状态|

**注**:仅返回 `grade.status = audited` 的成绩;未审核的对学生不可见。
