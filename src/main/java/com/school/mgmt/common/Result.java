package com.school.mgmt.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 统一返回体。所有 Controller 方法的返回类型都是 Result<T>(或 Result<Void>)。
 * 形状:{ "code": 0, "msg": "ok", "data": {...} }
 *
 * 接口文档 1.2 规定 data 字段始终存在(可以为 null),是和前端的合同。
 * 全局 Jackson 策略 default-property-inclusion=NON_NULL 会删掉 null 字段,
 * 这里 @JsonInclude(ALWAYS) 覆盖全局策略,确保 Result 的三个字段始终输出。
 * 业务 DTO 字段不受影响,仍按 NON_NULL 处理(例如 admin 角色 ref_id=null 不输出)。
 *
 * 构造器私有,强制走静态工厂方法:
 *   Result.ok()                            —— 无 data 的成功
 *   Result.ok(T data)                      —— 带 data 的成功
 *   Result.fail(ResultCode rc)             —— 失败,msg 取枚举默认值
 *   Result.fail(ResultCode rc, String msg) —— 失败,自定义 msg(覆盖枚举默认)
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public class Result<T> {

    private int code;
    private String msg;
    private T data;

    private Result() {
    }

    public static <T> Result<T> ok() {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = ResultCode.SUCCESS.getMsg();
        r.data = null;
        return r;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = ResultCode.SUCCESS.getMsg();
        r.data = data;
        return r;
    }

    public static <T> Result<T> fail(ResultCode rc) {
        Result<T> r = new Result<>();
        r.code = rc.getCode();
        r.msg = rc.getMsg();
        r.data = null;
        return r;
    }

    public static <T> Result<T> fail(ResultCode rc, String customMsg) {
        Result<T> r = new Result<>();
        r.code = rc.getCode();
        r.msg = customMsg;
        r.data = null;
        return r;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public T getData() {
        return data;
    }
}
