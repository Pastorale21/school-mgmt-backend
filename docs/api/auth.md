# 认证模块 `/api/auth`

> **设计思路**:登录返回 token + 用户基本信息,前端拿 role 决定跳转哪个首页。退出登录用 token 黑名单实现(放 Redis)。修改密码后建议让旧 token 失效,强制重新登录。

## auth-1 用户登录

|项|内容|
|---|---|
|URL|`POST /api/auth/login`|
|权限|🟢|

**请求体**

|字段|类型|必填|说明|
|---|---|---|---|
|username|string|是|长度 1–32|
|password|string|是|长度 6–32|

**请求示例**

```json
{ "username": "20230101", "password": "abc123" }
```

**返回 data**

|字段|类型|说明|
|---|---|---|
|token|string|JWT|
|expires_in|int|有效期(秒)|
|user_id|int|user 表主键|
|username|string|用户名|
|role|string|`admin` / `teacher` / `student`|
|name|string|真实姓名|
|ref_id|string|学号或工号;管理员为 null|

**响应示例**

```json
{
  "code": 0, "msg": "ok",
  "data": {
    "token": "eyJhbGc...",
    "expires_in": 7200,
    "user_id": 1001,
    "username": "20230101",
    "role": "student",
    "name": "张三",
    "ref_id": "20230101"
  }
}
```

**错误码**

|code|msg|
|---|---|
|1001|用户名或密码错误(用户名不存在与密码错共用此码,防止用户名枚举)|
|1005|账号已停用|
|9001|参数错误|

---

## auth-2 退出登录

|项|内容|
|---|---|
|URL|`POST /api/auth/logout`|
|权限|⚪|

**请求体**:无

**返回 data**:`null`

**说明**:服务端将当前 token 加入黑名单(Redis,有效期 = token 剩余有效期),后续该 token 请求一律返回 1002。

---

## auth-3 获取当前登录用户信息

|项|内容|
|---|---|
|URL|`GET /api/auth/me`|
|权限|⚪|

**返回 data**:同 `auth-1` 中除 `token`、`expires_in` 外的所有字段,额外可加:

|字段|类型|说明|
|---|---|---|
|email|string|邮箱|
|phone|string|手机号|
|last_login_at|string|上次登录时间|

**用途**:前端刷新页面后,用 token 换一份用户信息,避免依赖 localStorage。

---

## auth-4 修改密码

|项|内容|
|---|---|
|URL|`PUT /api/auth/password`|
|权限|⚪|

**请求体**

|字段|类型|必填|说明|
|---|---|---|---|
|old_password|string|是|原密码|
|new_password|string|是|新密码,长度 6–32|

**返回 data**:`null`

**业务**:成功后将当前 token 加入黑名单,要求用户重新登录。

**错误码**

|code|msg|
|---|---|
|1006|原密码错误|
|1007|新密码格式不合法|
