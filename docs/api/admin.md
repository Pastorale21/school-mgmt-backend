# 五、管理员模块 `/api/admin`

> **设计思路**:管理员接口最多但最套路化,基本是"对每张表做增删改查"。这里只列关键接口,纯 CRUD 的不展开字段(参考对应 ER 表即可)。

## 5.1 用户管理 `/api/admin/users`

|接口|方法 + URL|说明|
|---|---|---|
|adm-U1|`GET /api/admin/users`|列表(支持 role / keyword / status 筛选 + 分页)|
|adm-U2|`GET /api/admin/users/{user_id}`|详情|
|adm-U3|`POST /api/admin/users`|新增用户(同时按 role 写 student/teacher)|
|adm-U4|`PUT /api/admin/users/{user_id}`|修改|
|adm-U5|`PUT /api/admin/users/{user_id}/status`|启用/停用|
|adm-U6|`POST /api/admin/users/{user_id}/reset-password`|重置密码(返回新密码)|
|adm-U7|`POST /api/admin/users/import`|批量导入(Excel 上传,返回成功/失败明细)|

**adm-U3 请求体示例**

```json
{
  "username": "20240501",
  "password": "init123",
  "role": "student",
  "email": "stu@x.edu",
  "phone": "13800000000",
  "profile": {
    "student_id": "20240501",
    "name": "李四",
    "gender": "M",
    "enroll_year": 2024,
    "major_id": 12,
    "class_name": "计科2401"
  }
}
```

> `profile` 内容随 `role` 不同而不同;teacher 时填教师字段,admin 时可省略。

---

## 5.2 院系/专业 `/api/admin/departments` `/api/admin/majors`

标准 CRUD:

|资源|URL 模板|
|---|---|
|院系列表/新增|`GET / POST /api/admin/departments`|
|院系详情/修改/删除|`GET / PUT / DELETE /api/admin/departments/{dept_id}`|
|专业列表/新增|`GET / POST /api/admin/majors`|
|专业详情/修改/删除|`GET / PUT / DELETE /api/admin/majors/{major_id}`|

**注**:删除前需检查关联(有学生/教师/课程时禁删,返回 9003 + 提示)。

---

## 5.3 课程管理 `/api/admin/courses`

CRUD,字段对应 `course` 表:

|接口|方法 + URL|
|---|---|
|列表|`GET /api/admin/courses`|
|详情|`GET /api/admin/courses/{course_id}`|
|新增|`POST /api/admin/courses`|
|修改|`PUT /api/admin/courses/{course_id}`|
|删除|`DELETE /api/admin/courses/{course_id}`|

**校验**:`regular_weight + exam_weight = 1.0`,否则 9001。

---

## 5.4 学期管理 `/api/admin/semesters`

|接口|方法 + URL|说明|
|---|---|---|
|列表|`GET /api/admin/semesters`||
|新增|`POST /api/admin/semesters`||
|修改|`PUT /api/admin/semesters/{semester_id}`||
|设为当前学期|`PUT /api/admin/semesters/{semester_id}/current`|自动把其他学期 is_current 置 0|
|切换阶段|`PUT /api/admin/semesters/{semester_id}/phase`|body: `{"phase": "选课"}`|

**phase 取值**:`未开始` / `选课` / `上课` / `成绩录入` / `结束`(具体按 ER 图 enum)

---

## 5.5 开课与排课 `/api/admin/offerings`

|接口|方法 + URL|说明|
|---|---|---|
|adm-O1|`GET /api/admin/offerings`|列表(按学期/课程/教师筛选)|
|adm-O2|`POST /api/admin/offerings`|开课(指定 course/teacher/semester/班次/容量)|
|adm-O3|`PUT /api/admin/offerings/{offering_id}`|修改|
|adm-O4|`DELETE /api/admin/offerings/{offering_id}`|删除(有人选过则禁删)|
|adm-O5|`POST /api/admin/offerings/{offering_id}/schedules`|添加上课时间|
|adm-O6|`PUT /api/admin/schedules/{schedule_id}`|修改时间|
|adm-O7|`DELETE /api/admin/schedules/{schedule_id}`|删除时间|

**adm-O2 请求体**

```json
{
  "course_id": "CS101",
  "teacher_id": "T001",
  "semester_id": 5,
  "class_section": 1,
  "capacity": 60,
  "schedules": [
    {
      "day_of_week": 1,
      "start_section": 1, "end_section": 2,
      "start_week": 1, "end_week": 16,
      "classroom": "教1-301"
    }
  ]
}
```

**校验**:

- (course_id, semester_id, class_section) 唯一,否则 3001
- 教师同一时间不能上两门课,否则 3002
- 教室同一时间不能被占,否则 3003

---

## 5.6 成绩审核 `/api/admin/grades`

|接口|方法 + URL|说明|
|---|---|---|
|adm-G1|`GET /api/admin/grades/pending`|待审核成绩列表(按 offering 聚合)|
|adm-G2|`GET /api/admin/offerings/{offering_id}/grades`|查看某门课的成绩明细|
|adm-G3|`POST /api/admin/offerings/{offering_id}/grades/audit`|审核通过|
|adm-G4|`POST /api/admin/offerings/{offering_id}/grades/reject`|打回(body: `{"reason":"xxx"}`),状态回 draft|

**adm-G3 业务**:

- 把该 offering 下所有 grade.status 从 submitted → audited
- 设置 audited_by = 当前 admin 的 user_id
- 触发学生 total_credits、gpa 重算
- 设置 enrollment.status = completed

**错误码**

|code|msg|
|---|---|
|5006|该课程成绩未提交,不可审核|
|5007|该课程成绩已审核|

---

## 5.7 GPA 规则 `/api/admin/gpa-rules`

|接口|方法 + URL|
|---|---|
|列表|`GET /api/admin/gpa-rules`|
|新增|`POST /api/admin/gpa-rules`|
|修改|`PUT /api/admin/gpa-rules/{rule_id}`|
|删除|`DELETE /api/admin/gpa-rules/{rule_id}`|

**校验**:[min_score, max_score) 区间不可重叠,合并后必须覆盖 [0, 100]。