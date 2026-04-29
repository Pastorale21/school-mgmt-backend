# 前端联调速查文档

> Apifox 是接口主文档(URL / 参数 / 字段 / 类型 → 看 Apifox)。
> 本文档只列 Apifox 上看不出来的"隐含约定"和"常踩的坑"。
> `docs/api/` 下的 `auth.md` / `student.md` / `teacher.md` / `admin.md` 是早期分模块文字说明,可作背景参考。

---

## 一、全局约定

- **统一返回体**:所有接口返回 `{ code, msg, data }`,`code = 0` 即成功;非 0 即业务错误,具体见 §三 错误码速查
- **JWT 鉴权**:`POST /api/auth/login` 拿 `data.token`,后续所有非公开接口在 Header 带 `Authorization: Bearer <token>`
  - 没带或解析失败 → `1002` 未登录或 token 无效
  - 过期 → `1003` token 已过期(过期重新登录,**没有 refresh token**)
  - 角色不对 → `1004` 无权限访问
- **字段命名 snake_case**:JSON 字段全部 snake_case(如 `student_id`、`course_name`、`enroll_year`)。前端拿到不要再转 camelCase,直接用
- **时间字符串**:LocalDateTime 序列化为 `"YYYY-MM-DD HH:mm:ss"`(例:`"2026-04-29 14:32:01"`),日期为 `"YYYY-MM-DD"`,**不**用时间戳
- **分页参数**:`page`(默认 1)+ `page_size`(默认 20,上限 100);返回结构 `{ total, page, page_size, list }`
- **BigDecimal**:JSON 里是 number 类型,如 `"gpa": 3.85`、`"credits": 3.0`,**不是 string**。注意精度:GPA 2 位、ratio 4 位
- **可空字段**:全局 Jackson 策略 `default-property-inclusion=NON_NULL`,值为 null 的字段**不出现在 JSON**(例:admin 的 `ref_id` 字段不会出现)。前端取字段前要判 `key in obj`
- **CORS**:开发期 `allowedOriginPatterns="*"`,前端任意源都能调,无需特殊处理

---

## 二、容易踩的坑

### 坑 1:keyword 是单关键字模糊搜,空格当字面量

- 列表接口的 `keyword` 参数走 SQL `LIKE '%kw%'`,**不会**拆词
- 例:`keyword=张 三` → 搜的是字符串 `"张 三"`(中间含空格),不会按"张" + "三"两个词搜
- 不同接口命中字段不同:adm-U 命中 username + student.name + teacher.name;adm-O 命中 course_name + teacher.name;adm-C 命中 course_id + course_name

### 坑 2:ENUM 字段所有可能取值

| 字段 | 可能值 | 备注 |
|---|---|---|
| `user.role` | `admin` / `teacher` / `student` | 英文,不是中文角色名 |
| `user.status` | `0` / `1` | TINYINT,0=停用 1=启用 |
| `enrollment.status` | `selected` / `dropped` / `completed` | 选课中 / 已退 / 已修完 |
| `grade.status` | `draft` / `submitted` / `audited` | 草稿 / 已提交 / 已审核 |
| `semester.phase` | `not_started` / `enrolling` / `teaching` / `grading` / `finished` | 学期 5 个阶段 |
| `semester.is_current` | `0` / `1` | 全表只能有 1 行 = 1 |
| `course.course_type` | `required` / `elective` / `general` / `practical` | 必修 / 选修 / 通识 / 实践 |
| `student.gender` | `M` / `F` | 单字符 |

枚举值都是英文小写,前端展示时自行映射成中文。

### 坑 3:可空字段(JSON 里直接没有)

- `grade.regular_score / exam_score / total_score / gpa`:教师未录入或未审核时这几个字段全是 null
- `student.gpa / total_credits`:从未审核过任何成绩的学生这两个值是 0(schema NOT NULL DEFAULT 0,**不会**出现 null)
- `user.email / phone / last_login_at`:可为空
- `audited_by`(grade 表):未审核时为 null;触发器兜底审核可能也是 null
- `course_schedule.classroom`:可为空
- 详情接口里 `student_profile / teacher_profile`:role=admin 的用户两者都不会出现

### 坑 4:学期阶段对操作的限制

| 阶段 phase | 学生选课 | 学生退课 | 教师录成绩 | 管理员改 offering | 管理员改 capacity |
|---|---|---|---|---|---|
| not_started | ❌ | ❌ | ❌ | ✅ | ✅ |
| enrolling | ✅ | ✅ | ❌ | ❌(只允许改 capacity) | ✅ |
| teaching | ❌ | ❌(配置定义) | ❌ | ❌ | ❌ |
| grading | ❌ | ❌ | ✅ | ❌ | ❌ |
| finished | ❌ | ❌ | ❌ | ❌ | ❌ |

不在合适阶段调操作 → 4001 / 4006 / 5001 / 3040 等阶段错误码。前端可在按钮置灰前先看 phase。

### 坑 5:权限边界 —— student_id / teacher_id 一律从 token 取

- 学生 / 教师视角的接口,后端从 JWT 解析出当前 user_id,自己反查 student_id / teacher_id
- 前端**不要**在 query 或 body 里传 student_id / teacher_id,后端不会信
- 越权访问他人资源(比如 teacher A 看 teacher B 的 offering grades)→ 1004 无权限

### 坑 6:学生只能看 audited 成绩

- `GET /api/student/grades`(stu-7)只返 `grade.status = 'audited'` 的成绩
- 教师录入(draft)+ 提交(submitted)阶段,学生看到的依然是空
- 直到管理员审核通过(audited),学生才能看见

### 坑 7:student.gpa 是触发器自动维护,前端不用刷

- 管理员审核成绩(adm-G3)后,后端**触发器** + Service 双重防御自动重算 student.gpa / total_credits
- 前端调完 adm-G3,直接重读 student 详情就能看到新 GPA,**不用调任何 refresh 接口**
- 同理 adm-G4 打回后,因为状态没回到 audited,GPA 不变

### 坑 8:GPA 规则缓存的两个接口职责

- `POST /api/admin/gpa-rules/refresh-cache`:**手动兜底**,正常情况下不需要调用
  - 只在"有人直接 SQL 改了 gpa_rule 表 + 应用没察觉"的紧急场景用
- `GET /api/admin/gpa-rules/cache-snapshot`:**调试用**,反映应用内存里的 GPA 规则
  - 与 `GET /api/admin/gpa-rules`(查 DB)对照,发现不一致就是失同步
- GR2/3/4(增删改 GPA 规则)写库后会自动刷缓存,前端正常 CRUD 就行

### 坑 9:重修课的成绩都计入 GPA

- 同一学生同一门课的多次 enrollment(不同 offering),每次 audited 的成绩**都算进 GPA 加权平均**
- 不取最高分。挂科(gpa = 0)也计入分母
- 前端展示历次成绩时不要去重

### 坑 10:`/api/ping` 已废弃

- HelloController 加了 `@Deprecated`,**前端不要调用**
- 实际部署后可能直接被网关过滤,前端不要依赖它做心跳

---

## 三、错误码速查

接口非 0 code 时,先在这查中文 msg。msg 文案后端固定,可以直接展示给用户。

### 0 成功

| code | msg |
|---|---|
| 0 | ok |

### 1xxx 认证

| code | msg |
|---|---|
| 1001 | 用户名或密码错误 |
| 1002 | 未登录或 token 无效 |
| 1003 | token 已过期 |
| 1004 | 无权限访问 |
| 1005 | 账号已停用 |
| 1006 | 原密码错误 |
| 1007 | 新密码格式不合法 |

### 2xxx 用户

| code | msg |
|---|---|
| 2001 | 用户名已存在 |
| 2002 | 学号或工号已存在 |
| 2003 | 不能停用自己 |

### 3xxx 课程 / 学期 / 开课

| code | msg |
|---|---|
| 3001 | 开课已存在(同课程+学期+班次) |
| 3002 | 教师时间冲突 |
| 3003 | 教室时间冲突 |
| 3010 | 课程编号已存在 |
| 3011 | 平时分与考试分权重之和必须等于 1.0 |
| 3012 | 课程已被开课引用,不可删除 |
| 3020 | 学期名称已存在 |
| 3021 | 学期开始日期必须早于结束日期 |
| 3023 | 已结束的学期不可设为当前学期 |
| 3030 | 学期阶段迁移非法,如需强制可加 force=true |
| 3040 | 当前学期阶段不允许此操作 |
| 3041 | 容量不能小于已选人数 |
| 3042 | 开课已被学生选课,不可删除 |
| 3043 | 排课不属于该开课 |

### 4xxx 选课

| code | msg |
|---|---|
| 4001 | 当前不在选课阶段 |
| 4002 | 已选过该课程 |
| 4003 | 课程容量已满 |
| 4004 | 与已选课程时间冲突 |
| 4005 | 超过本学期选课学分上限 |
| 4006 | 当前不在退课阶段 |
| 4007 | 选课记录不属于当前用户 |
| 4008 | 该课程不可退 |

### 5xxx 成绩

| code | msg |
|---|---|
| 5001 | 当前不在成绩录入阶段 |
| 5002 | 分数超出范围 |
| 5003 | 成绩已提交,不可修改 |
| 5004 | 存在未录入成绩的学生 |
| 5005 | 已提交,不可重复操作 |
| 5006 | 该课程成绩未提交,不可审核 |
| 5007 | 该课程成绩已审核 |
| 5008 | 该课程没有可打回的成绩 |

### 6xxx GPA 规则

| code | msg |
|---|---|
| 6001 | GPA 规则区间存在缝隙,合并后未覆盖 [0, 100] |
| 6002 | GPA 规则区间存在重叠 |
| 6003 | min_score 必须严格小于 max_score |

### 9xxx 系统

| code | msg |
|---|---|
| 9001 | 参数错误(具体原因看 msg 详情) |
| 9002 | 资源不存在 |
| 9003 | 操作冲突 |
| 9999 | 服务器内部错误 |

> **9001 的 msg 是动态拼的**(例:`"username: must not be blank"`、`"dept_id 不存在"`),前端展示原 msg 即可。

---

## 四、特殊接口说明

只列**最容易出错或行为不直观**的接口,字段类型见 Apifox。

### 1. stu-4 选课 `POST /api/student/enrollments`

- **多重校验顺序**:阶段(4001) → 课程存在(9002) → 已选过(4002) → 时间冲突(4004) → 学分上限(4005) → 容量(4003)
- **并发竞争**:多个学生同时抢最后一个名额,会有 1 个返 0,其他全 4003,这是**正常行为**
- 死锁优雅降级:极少数情况下 InnoDB 触发死锁也降级为 4003 不会 500
- 前端"加入选课"按钮可以禁用 loading,避免重复点击,但不要禁用太久(有可能成功了)

### 2. tea-3 录成绩(批量)`PUT /api/teacher/offerings/{offering_id}/grades`

- 顶层 code=0 不代表全部成功,要看 `data.success_count / fail_count / fails`
- `data.fails` 是数组,每个元素 `{ enrollment_id, msg }`,前端**必须把这个列表展示出来**,告诉教师哪些学生没录上、原因是什么
- 单条失败原因:分数超出范围、enrollment 不属于此开课、学生已退课、grade 已 audited 等
- 顶层非 0:整批拒绝(权限错、阶段错等),fails 为空

### 3. adm-G3 审核 `POST /api/admin/offerings/{offering_id}/grades/audit`

- 审核走双重防御:Service 显式 CALL 存储过程 + 触发器自动 fire
- 审核通过后:`grade.status = audited`、`enrollment.status = completed`、**`student.gpa` 自动重算**
- 前端调完 adm-G3 直接重读 student 详情即可看到新 GPA,**无需手动刷新**
- audited 是终态,只能 G4 reject submitted 状态,不能 reject audited

### 4. adm-O2 新增开课 `POST /api/admin/offerings`

- 请求体含嵌套 `schedules: []`,每段是 `(day_of_week, start_section, end_section, start_week, end_week, classroom)`
- 校验顺序:学期阶段(3040) → course/teacher/semester 存在(9002) → schedules 内部互斥(3002)→ UK 冲突(3001) → 教师全库冲突(3002) → 教室全库冲突(3003)
- 失败 msg 含具体冲突的 `schedule_id`,前端可以提示"与 schedule_id=X 时间冲突"
- 周次不重叠不算冲突(例 1-8 周 vs 9-16 周同时间同教室合法)

### 5. adm-U7 Excel 批量导入 `POST /api/admin/users/import`

- multipart/form-data,字段:`role`(student / teacher,**不支持 admin**)+ `file`(.xlsx,5MB 上限)
- 走"先校验后批量"语义:任一行错 → 整批 reject(`success_count=0`),`fails[]` 含每行 `row_index + msg`
- 文件级错(无效 .xlsx、role 缺失)→ 返 9001 顶层错,不进 fails
- 前端把 fails 列表渲染成"第 N 行 + 原因",方便教务调整 Excel 重传
- 文件首字节非 `PK`(zip 头)直接拒,不会解析坏文件

---

## 五、联调环境

### 后端地址

| 环境 | URL | 备注 |
|---|---|---|
| 本地开发 | `http://127.0.0.1:8080` | 后端同学本机起的 Spring Boot |
| 公网部署 | `http://115.120.93.161:8080` | 答辩 / 真机联调用 |

### 测试账号(密码统一 `Test@123`,admin 例外)

| 角色 | 用户名 | 密码 | 备注 |
|---|---|---|---|
| 管理员 | `admin` | `Admin@123` | |
| 教师 | `T0001` / `T0002` / `T0003` | `Test@123` | T0001=王老师 / T0002=李老师 / T0003=赵老师 |
| 学生 | `20240101` / `20240102` / `20240103` | `Test@123` | 计算机学院计科 1 班 |
| 学生 | `20240201` / `20240202` | `Test@123` | 计算机学院软工 1 班 |
| 学生 | `20240301` | `Test@123` | 数学学院数应 1 班 |

### 调试路径

- **接口文档(主)**:Apifox 项目 school-mgmt
- **错误码 / 隐含约定(本文)**:`docs/FRONTEND_QUICK_REFERENCE.md`
- **历史接口分模块文字说明**:`docs/api/{auth,student,teacher,admin}.md`(早期 30 接口的字段说明,可作参考)
- **联调出问题先看返回体的 `code` + `msg`,99% 在 §三 错误码速查里能找到**

### 联系

- 后端同学:在群里贴 curl 命令 + 返回体,一般能直接定位
- 不确定字段就看 Apifox,Apifox 没有就在群里问别想当然
