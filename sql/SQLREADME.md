# 数据库初始化脚本

## 文件清单

| 文件 | 用途 | 必需? |
|---|---|---|
| `01_schema.sql` | 建表(12 张表 + 索引 + 外键 + CHECK) | ✅ 必需 |
| `02_init_data.sql` | 初始数据:GPA 规则、admin 账号、当前学期 | ✅ 必需 |
| `03_test_data.sql` | 测试数据:院系/专业/师生/课程 | ⏰ 开发期用,正式环境别跑 |
| `04_triggers_and_procs.sql` | **作业 §8 兑现**:存储过程 `recalc_student_gpa(student_id)` + 触发器 `trg_grade_audit_recalc`(grade 跨入 audited 时自动重算 student.gpa) | ✅ 必需 |

> **04 的部署前置**:school_app 需要能创建触发器/函数。若 binlog 开着且账号无 SUPER 权限,
> 需由 root 执行一次 `SET GLOBAL log_bin_trust_function_creators = 1;` 并把这行加到
> `/etc/mysql/mysql.conf.d/mysqld.cnf` 的 `[mysqld]` 段持久化。
> 装载完成后,`information_schema.routines / triggers` 里都能看到 DEFINER=`school_app@%`。

## 执行顺序

**严格按序执行**,后面的依赖前面的。

### 方式一:IDEA Database 工具(推荐)

1. 打开 IDEA Database 面板,展开 `school-mgmt` 数据源
2. 双击 `school_mgmt` 库,把它设为默认 schema
3. 把 `01_schema.sql` 拖到 IDEA 编辑器,顶部数据源选择 `school-mgmt`,按 `⌘+回车` 全部执行
4. 同样方式执行 `02_init_data.sql`
5. 同样方式执行 `03_test_data.sql`(开发期才跑)

### 方式二:命令行(本机要装 mysql 客户端)

通过 SSH 隧道,Mac 上跑(隧道得开着):

```bash
mysql -h 127.0.0.1 -P 3306 -u school_app -p school_mgmt < 01_schema.sql
mysql -h 127.0.0.1 -P 3306 -u school_app -p school_mgmt < 02_init_data.sql
mysql -h 127.0.0.1 -P 3306 -u school_app -p school_mgmt < 03_test_data.sql
```

## 默认账号

执行完 `02_init_data.sql` 后:

| 角色 | 用户名 | 密码 | 备注 |
|---|---|---|---|
| 管理员 | `admin` | `Admin@123` | ⚠️ 上线前必改 |

执行完 `03_test_data.sql` 后,新增 9 个测试账号:

| 角色 | 用户名 | 密码 |
|---|---|---|
| 教师 | `T0001`, `T0002`, `T0003` | `Test@123` |
| 学生 | `20240101` ~ `20240103`, `20240201`, `20240202`, `20240301` | `Test@123` |

> 密码哈希用 BCrypt 算法(cost=10),Spring Security 默认就用这个,可以直接 `BCryptPasswordEncoder.matches()` 校验。

## 重新初始化(开发期常用)

`01_schema.sql` 顶部有 `DROP TABLE IF EXISTS`,**重复执行会清空所有数据并重建表结构**。开发期表结构改了想重置,直接重跑这三个文件即可。

⚠️ 上线后**绝对不能跑**,会清空全部数据。

## 字段补充说明

| 项 | 取值 | 说明 |
|---|---|---|
| `user.role` | `admin` / `teacher` / `student` | |
| `user.status` | `1`=启用 / `0`=停用 | |
| `course.course_type` | `required` / `elective` / `general` / `practical` | 必修/选修/通识/实践 |
| `semester.phase` | `not_started` / `enrolling` / `teaching` / `grading` / `finished` | 未开始/选课/上课/录成绩/结束 |
| `enrollment.status` | `selected` / `dropped` / `completed` | 已选/已退/已完成 |
| `grade.status` | `draft` / `submitted` / `audited` | 草稿/已提交/已审核 |
| `course_schedule.day_of_week` | `1–7` | 周一到周日 |
| `student.gender` | `M` / `F` | |

## 应用层维护职责(数据库不会自动算)

下面这些字段是**冗余字段**,加在表里是为了查询快。改动相关数据时,**业务代码必须同步更新**:

| 字段 | 何时更新 |
|---|---|
| `course_offering.current_count` | 选课成功 +1,退课 -1 |
| `student.total_credits` | 审核通过且分数 ≥ 60 时累加该课学分 |
| `student.gpa` | 审核通过后,根据该生所有 audited 成绩重算 |
| `grade.total_score` | 录入 regular_score / exam_score 后,按 course 的权重计算 |
| `grade.gpa` | 录入 total_score 后,按 gpa_rule 查表计算 |

## ER 图实现差异说明

为了数据完整性和可调试性,在严格按 ER 图建表的基础上,补了以下几样(都是不影响业务逻辑的"补强",不算偏离设计):

- 给所有需要的字段补了 `NOT NULL` / `DEFAULT`
- 加了若干 `CHECK` 约束(分数 0–100、capacity > 0、weight 之和 = 1 等)
- 加了若干索引:`idx_student_status`、`idx_role_status`、`idx_classroom_week` 等
- `created_at` / `updated_at` 仅 ER 图里画了的字段保留,其他表暂未加(后期需要审计可加)
- 外键策略:大部分 `RESTRICT`(防误删),`course_schedule → course_offering` 用 `CASCADE`(改课就改时间),`grade.audited_by → user` 用 `SET NULL`(审核人账号销户不影响成绩)

## 验证已通过

本套 SQL 在 MySQL 8.0 兼容环境实测:
- 12 张表全部建成
- 25 行测试数据全部插入
- JOIN 查询正常
- 外键 / 唯一约束 / CHECK 约束全部生效
- BCrypt 密码哈希可被 Spring Security 直接验证

## 之后改了 ER 图怎么办?

新增字段或表:写新的迁移 SQL(比如 `04_add_xxx.sql`),不要修改 01–03 的历史文件。

如果还在开发期,数据可以丢:直接修改 `01_schema.sql` 然后重跑全部三个文件,简单直接。
