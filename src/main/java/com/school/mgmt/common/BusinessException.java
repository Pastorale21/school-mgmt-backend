package com.school.mgmt.common;

/**
 * 业务异常。所有业务错误一律抛它,GlobalExceptionHandler 统一捕获转 Result.fail。
 *
 * 必须继承 RuntimeException —— Spring @Transactional 默认只对 RuntimeException 回滚;
 * 若误继承 Exception(checked),事务不会自动回滚,会留下脏数据。
 */
public class BusinessException extends RuntimeException {

    private final ResultCode resultCode;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }

    public BusinessException(ResultCode resultCode, String customMsg) {
        super(customMsg);
        this.resultCode = resultCode;
    }

    public ResultCode getResultCode() {
        return resultCode;
    }
}
