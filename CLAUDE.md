# school-mgmt 项目说明(Claude Code 必读)

> 这是一个**学生学习项目**(数据库课程作业),开发者是新手。
> 优先**清晰可读、贴近主流教程**,**不要过度抽象**。
> 看到"听起来高级"的技术(AOP 切面、事件总线、设计模式),先问自己:这个项目真的需要吗?基本上答案都是"不需要"。

---

## 1. 项目概览

- **项目名**:school-mgmt(学生管理系统)
- **规模**:约 30 个 REST 接口,12 张 MySQL 表
- **角色**:管理员、教师、学生
- **前后端分离**:本仓库只负责后端,提供 JSON API
- **部署目标**:Ubuntu 22.04 远程主机(开发期通过 SSH 隧道连接)

---

## 2. 技术栈

| 层 | 选型 | 版本 |
|---|---|---|
| 语言 | Java | 17 |
| 框架 | Spring Boot | 3.5.13(**不要升 4.x**) |
| ORM | MyBatis(`mybatis-spring-boot-starter`) | 3.0.5 |
| 鉴权 | JWT(`jjwt`) | 0.12.6 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis(JWT 黑名单 + 选课防超卖预留) | —— |
| 校验 | `spring-boot-starter-validation`(jakarta) | —— |
| 工具 | Lombok | —— |
| 构建 | Maven(已配阿里云镜像) | —— |

**禁止引入**(没必要的依赖):Spring Security(后期写 JWT 时已 exclude)、JPA/Hibernate、MapStruct、Hutool 全家桶、Swagger(后期再加)。

---

## 3. 包结构(按层划分)

```
com.school.mgmt
├── controller/      所有 Controller(@RestController)
├── service/         业务接口与实现(同包,不分 impl 子包)
├── mapper/          MyBatis Mapper 接口(*.xml 在 resources/mapper/)
├── entity/          数据库实体类(对应 12 张表)
├── dto/             Request / Response DTO(必要时再分 dto/auth、dto/student 子包)
├── common/          Result、ResultCode、BusinessException、GlobalExceptionHandler
├── config/          各类 @Configuration(WebMvcConfig 等)
├── interceptor/     JwtInterceptor 等
├── util/            JwtUtil、PasswordUtil 等纯工具
└── context/         UserContext(ThreadLocal 包装)
```

**约定**:

- 包按"代码扮演的角色"划分,不要按业务模块再切一刀。30 个接口的规模,按层就够。
- Service 接口和实现类**放在同一个包**,不要建 `service/impl/`。学习项目避免无意义层级。
- DTO 文件**多了再分子包**,不要一上来就分。

---

## 4. 命名约定

### 4.1 类命名

| 类型 | 后缀 | 示例 |
|---|---|---|
| 数据库实体 | 无后缀,与表名 PascalCase 对齐 | `User`、`Student`、`CourseOffering` |
| 前端入参 DTO | `Request` | `LoginRequest`、`EnrollRequest` |
| 后端返回 DTO | `Response` | `LoginResponse`、`CourseListResponse` |
| Controller | `Controller` | `AuthController`、`StudentController` |
| Service 接口 | `Service` | `AuthService` |
| Service 实现 | `ServiceImpl` | `AuthServiceImpl` |
| Mapper | `Mapper` | `UserMapper` |
| 异常 | `Exception` | `BusinessException` |

### 4.2 方法命名

- Controller:动词,直白。`login`、`enroll`、`listMyCourses`
- Service:同上,体现业务意图,而不是 SQL 动作
- Mapper:`selectXxx` / `insertXxx` / `updateXxx` / `deleteXxx`,贴近 SQL

### 4.3 数据库 ↔ Java 字段映射

- 数据库:`snake_case`(如 `enroll_year`、`course_id`)
- Java:`camelCase`(如 `enrollYear`、`courseId`)
- MyBatis 已开启 `map-underscore-to-camel-case`,Mapper 里**不要手写 `<resultMap>` 做这层转换**

---

## 5. 统一返回与错误处理

### 5.1 统一返回 `Result<T>`

所有 Controller 方法的返回类型都是 `Result<T>`(或 `Result<Void>`)。形状:

```json
{ "code": 0, "msg": "ok", "data": { ... } }
```

`code` 规则:

- `0` —— 成功
- 其他 —— 错误,取自 `ResultCode` 枚举

### 5.2 错误码分段(ResultCode)

| 段 | 用途 |
|---|---|
| 1xxx | 认证(token 无效、登录失败、密码错误) |
| 2xxx | 用户/账号(账号停用、用户不存在) |
| 3xxx | 课程/开课/学期 |
| 4xxx | 选课(名额满、时间冲突、已选过) |
| 5xxx | 成绩(成绩不存在、状态不合法) |
| 9xxx | 系统级(参数校验失败、内部错误) |

具体每个错误码,参见 `docs/api/` 下接口文档。

### 5.3 异常处理

- **业务错误一律抛 `BusinessException(ResultCode.XXX)`**,不要在 Service 里 `return Result.fail(...)`。Service 层**只关心业务**,不直接构造返回体。
- `GlobalExceptionHandler`(`@RestControllerAdvice`)统一捕获:
    - `BusinessException` → `Result.fail(code, msg)`
    - `MethodArgumentNotValidException` → 9xxx,拼出第一个字段错误信息
    - `Exception` 兜底 → 9999 系统错误,日志 `error` 级
- Controller 不写 try/catch,异常向上抛即可。

---

## 6. 参数校验

- 入参 DTO 字段挂 `jakarta.validation` 注解(`@NotBlank`、`@Size`、`@Min`、`@Pattern` 等)
- Controller 方法参数前加 `@Valid`(配合 `@RequestBody`)或 `@Validated`(类级,用于 `@RequestParam`)
- **不要在 Controller 或 Service 里手写 if/else 做基础格式校验**,该用注解
- 复杂业务校验(比如"选课不能时间冲突")才放 Service,这种属于业务规则不属于格式校验

---

## 7. 鉴权(JWT)

### 7.1 流程

1. 登录成功 → `JwtUtil.generate(userId, role)` 签出 token
2. 前端后续请求带 `Authorization: Bearer <token>`
3. `JwtInterceptor` 拦截 → 验签 + 查 Redis 黑名单 + 解析 → 写入 `UserContext`(ThreadLocal)
4. 业务代码用 `UserContext.getUserId()` / `UserContext.getRole()` 拿当前用户
5. 退出登录:把 token 加入 Redis 黑名单,key=`jwt:blacklist:<token>`,TTL=token 剩余有效期

### 7.2 配置

```yaml
jwt:
  secret: ${JWT_SECRET:dev-only-secret-please-replace-in-prod-xxxxxxxxxxxx}
  expire-minutes: 120
```

- 有效期 **2 小时**
- **不做 refresh token**,过期重新登录
- 密钥用 `${JWT_SECRET:default}` 语法,部署时环境变量覆盖
- **永远不要把真实密钥写进代码或提交到 Git**

### 7.3 拦截器放行规则

- 放行:`/api/auth/login`、`/api/ping`、Swagger 路径(若启用)
- 其他全部要 token
- 角色权限:Controller 方法上靠 `UserContext.getRole()` 自行判断,或写一个 `@RequireRole` 自定义注解(后期需要时再加,**第一版不要写**)

---

## 8. 事务与冗余字段维护

### 8.1 默认规则

- **写操作的 Service 方法**(insert / update / delete / 跨表)**统一加 `@Transactional`**
- 只读方法不加
- 不要在 Controller 加 `@Transactional`,事务边界永远在 Service

### 8.2 冗余字段(应用层维护,数据库不会自动算)

| 字段 | 维护时机 | 维护逻辑 |
|---|---|---|
| `course_offering.current_count` | 选课成功后 +1;退课/状态改 dropped 时 -1 | `EnrollmentService` 内 |
| `grade.total_score` | 录成绩时 | `regular_score * regular_weight + exam_score * exam_weight`,保留两位小数 |
| `grade.gpa` | 录成绩时 | 按 `gpa_rule` 表查段(`min_score <= total_score <= max_score`)取 gpa |
| `student.total_credits` | 成绩状态从 submitted → audited 时 | `SUM(course.credits)` for `grade.status='audited' AND total_score>=60` |
| `student.gpa` | 同上 | 加权平均:`SUM(credits * grade.gpa) / SUM(credits)`,同样的过滤条件 |

### 8.3 实现风格

- **Service 层手动维护**,不用触发器、不用 AOP 切面、不用 Spring Event
- 多步操作放在同一个 `@Transactional` 方法里,要么都成,要么都回滚
- Service 类的 Javadoc 上**列出该 Service 维护的冗余字段**,提醒后续维护

### 8.4 防超卖(选课)

- 查 `course_offering` 容量时用 `SELECT ... FOR UPDATE`(行锁,事务里)
- Redis 限流第一版**不做**,等真有压测需求再加

---

## 9. MyBatis 约定

- Mapper 接口在 `mapper/`,对应 XML 在 `src/main/resources/mapper/<MapperName>.xml`
- 简单单表 CRUD 可在接口上用注解(`@Select`、`@Insert`),**多表 JOIN、动态 SQL 一律走 XML**
- XML 里的 `parameterType` / `resultType` 写**全限定类名**或在 `mybatis.type-aliases-package` 里注册过的别名
- **绝对不要拼字符串 SQL**,所有用户输入用 `#{}`,绝不用 `${}`(除了排序字段名这种受控场景)
- 复杂查询返回字段多于 entity 时,**新建 Response DTO** 当 `resultType`,不要硬塞回 entity

---

## 10. 数据库重要约束(写代码前必读)

- `enrollment` 唯一键 `(student_id, offering_id)` —— 同一 offering 不能选两次,**重修必须是不同学期的新 offering**
- `grade.status` 三态:`draft` → `submitted` → `audited`,**只有 audited 才对学生可见**
- `course.regular_weight + course.exam_weight = 1.00`,数据库有 CHECK
- `course_offering` 唯一键 `(course_id, semester_id, class_section)`
- ENUM 字段全用英文标识(`admin`、`teacher`、`student`、`enrolling`、`teaching` 等),**展示给前端时由后端转中文**

---

## 11. 配置与环境

### 11.1 application.yml 关键项(已配)

- 数据源:`127.0.0.1:3306`(SSH 隧道指向远程 MySQL)
- Redis:`127.0.0.1:6379`(同上)
- MyBatis:`map-underscore-to-camel-case=true`、SQL 日志开
- 端口:`8080`
- Spring Security 自动配置已 `exclude`(目前不需要)

### 11.2 多环境

- 第一版**不分 profile**,只有一个 `application.yml`
- 等部署到远程服务器时再拆 `application-dev.yml` / `application-prod.yml`,现在不要提前抽

---

## 12. Git 与提交

- 提交信息中文 OK,**短句、说清楚做了什么**
- 一个功能一个提交,不要"晚上的代码"这种聚合提交
- `.gitignore` 必含:`target/`、`*.iml`、`.idea/`、`logs/`、`application-local.yml`(若有本地覆盖)
- **任何包含真实密码、密钥、IP 的文件都不准提交**

---

## 13. 给 Claude Code 的工作风格要求

1. **小步快跑**:一次只完成一个有清晰边界的任务(比如"实现 auth-1 登录"),做完等确认再下一步,不要一口气把整个模块写完。
2. **解释代码用途**:给代码块时,在前面用一两句中文说"这段在干啥",而不是只贴代码。
3. **关键决策先解释再问**:遇到没在本文档定义的取舍(比如某个查询要不要加索引、要不要拆 Service),**先解释选项再让开发者决定**,不要替开发者默认。
4. **不要引入新依赖**:除非本文档第 2 节明确允许或开发者同意,**不要往 pom.xml 加新东西**。
5. **不要重构现有代码**:除非开发者明确要求,看到看似可优化的代码也保持原样。
6. **跟接口文档对齐**:实现接口时,先读 `docs/api/` 下对应文档,严格按规格的字段名、错误码来,不要自己发明字段。
7. **不要写测试用例**(除非开发者明确要求):学习项目第一阶段以接口跑通为目标,单元测试和集成测试后期再补。
8. **不要主动加日志埋点 / 监控 / 性能优化代码**,等开发者提出需求再说。

---

## 14. 关键文件位置

- ER 图:`ER图`(graphviz 源码,项目根)
- SQL 初始化:`sql/01_schema.sql` / `sql/02_init_data.sql` / `sql/03_test_data.sql`
- 接口文档:`docs/api/*.md`(按模块拆分:`auth.md` / `student.md` / `teacher.md` / `admin.md`)
- 全局配置:`src/main/resources/application.yml`
- Mapper XML:`src/main/resources/mapper/*.xml`

---

## 15. 当前进度(随项目推进更新)

- ✅ 数据库 schema + 初始化数据已就绪
- ✅ Spring Boot 项目骨架启动成功,`/api/ping` 返回 JSON 正常
- ⏳ **下一步:Step 1 基础设施**(Result / ResultCode / BusinessException / GlobalExceptionHandler / JwtUtil / JwtInterceptor / WebMvcConfig / UserContext)
- ⏳ Step 2:auth-1 登录接口(打通 Controller → Service → Mapper → MySQL → JWT 整条链路)
- ⏳ Step 3+:其他 29 个接口按模块铺开