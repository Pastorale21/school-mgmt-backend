package com.school.mgmt.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。Controller 不写 try/catch,异常向上抛,这里统一转 Result.fail。
 *
 * HTTP 状态码一律返回 200 —— 业务错误也是"正常完成的请求",前端按返回体里的 code 判断,
 * 不混淆 HTTP 层(网络/网关错误)和业务层错误。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常:打 INFO 日志,正常返回业务错误码 */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException ex) {
        log.info("业务异常: code={}, msg={}", ex.getResultCode().getCode(), ex.getMessage());
        return Result.fail(ex.getResultCode(), ex.getMessage());
    }

    /** @RequestBody + @Valid 校验失败 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException ex) {
        FieldError first = ex.getBindingResult().getFieldError();
        String detail = (first == null)
                ? ResultCode.PARAM_INVALID.getMsg()
                : first.getField() + ": " + first.getDefaultMessage();
        log.info("参数校验失败: {}", detail);
        return Result.fail(ResultCode.PARAM_INVALID, detail);
    }

    /** @RequestParam / @PathVariable 上挂校验注解时触发 */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraint(ConstraintViolationException ex) {
        String detail = ex.getConstraintViolations().stream()
                .findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse(ResultCode.PARAM_INVALID.getMsg());
        log.info("参数校验失败: {}", detail);
        return Result.fail(ResultCode.PARAM_INVALID, detail);
    }

    /** 兜底:未预期的异常打 ERROR 日志,返回 9999 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception ex) {
        log.error("系统未预期异常", ex);
        return Result.fail(ResultCode.SYSTEM_ERROR);
    }
}
