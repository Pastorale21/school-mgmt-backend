# 四、教师模块 `/api/teacher`

> **设计思路**:教师只能看/操作自己开的课。成绩录入用"草稿(draft) → 提交(submitted) → 管理员审核(audited)"三态,提交后教师不能再改。

## tea-1 查看我开的课

|项|内容|
|---|---|
|URL|`GET /api/teacher/offerings`|
|权限|🟡|

**Query 参数**

|字段|类型|必填|说明|
|---|---|---|---|
|semester_id|int|否|默认当前学期|

**返回 data.list 单项**

|字段|类型|说明|
|---|---|---|
|offering_id|int||
|course_id|string||
|course_name|string||
|class_section|int||
|credits|number||
|capacity|int||
|current_count|int||
|schedules|array|上课时间|
|grade_status|string|`not_started` / `partial` / `submitted` / `audited`|

---

## tea-2 查看选课名单

|项|内容|
|---|---|
|URL|`GET /api/teacher/offerings/{offering_id}/students`|
|权限|🟡|

**Query 参数**

|字段|类型|必填|说明|
|---|---|---|---|
|keyword|string|否|学号/姓名模糊搜索|
|page|int|否||
|page_size|int|否||

**返回 data.list 单项**

| 字段            | 类型      | 说明           |
| ------------- | ------- | ------------ |
| enrollment_id | int     |              |
| student_id    | string  | 学号           |
| name          | string  | 姓名           |
| class_name    | string  | 班级           |
| major_name    | string  | 专业           |
| is_retake     | boolean | 是否重修         |
| regular_score | number  | 平时分(可能 null) |
| exam_score    | number  | 考试分(可能 null) |
| total_score   | number  | 总分(可能 null)  |
| grade_status  | string  | grade.status |

**校验**:offering 必须属于当前教师,否则 1004。

---

## tea-3 录入/修改成绩(批量)

|项|内容|
|---|---|
|URL|`PUT /api/teacher/offerings/{offering_id}/grades`|
|权限|🟡|

**请求体**

```json
{
  "grades": [
    { "enrollment_id": 1001, "regular_score": 85, "exam_score": 90 },
    { "enrollment_id": 1002, "regular_score": 70, "exam_score": 75 }
  ]
}
```

**业务**

```
1. 该 offering 属于当前教师          → 否则 1004
2. offering 当前学期处于"成绩录入阶段" → 否则 5001
3. 对每条:
   - 校验 enrollment 属于此 offering
   - 校验分数范围 [0, 100]
   - 计算 total_score = regular*regular_weight + exam*exam_weight
   - 按 gpa_rule 计算单科 gpa
   - upsert grade,status 保持 draft
4. 返回每条成功/失败明细
```

**返回 data**

|字段|类型|说明|
|---|---|---|
|success_count|int||
|fail_count|int||
|fails|array|失败明细 `{enrollment_id, msg}`|

**错误码**

|code|msg|
|---|---|
|5001|当前不在成绩录入阶段|
|5002|分数超出范围|
|5003|成绩已提交,不可修改|

---

## tea-4 提交成绩(整门课)

|项|内容|
|---|---|
|URL|`POST /api/teacher/offerings/{offering_id}/grades/submit`|
|权限|🟡|

**业务**

```
1. 该 offering 所有 enrollment 都已有 grade 且分数完整 → 否则 5004
2. 全部 grade.status: draft → submitted
3. 提交后教师不可修改,等管理员审核
```

**错误码**

|code|msg|
|---|---|
|5004|存在未录入成绩的学生|
|5005|已提交,不可重复操作|
