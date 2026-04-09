package com.ai.cloud.common.core.exception;

import com.ai.cloud.common.core.constants.Constants;

import lombok.Getter;
import lombok.Setter;

/** 业务异常类. */
@Getter
@Setter
public class BusinessException extends RuntimeException {

    /** 异常代码 */
    private Integer code;

    /**
     * 构造函数.
     *
     * @param message 异常消息
     */
    public BusinessException(final String message) {
        super(message);
        this.code = Constants.DEFAULT_ERROR_CODE;
    }

    /**
     * 构造函数.
     *
     * @param errorCode 异常代码
     * @param message 异常消息
     */
    public BusinessException(final Integer errorCode, final String message) {
        super(message);
        this.code = errorCode;
    }

    /**
     * 构造函数.
     *
     * @param message 异常消息
     * @param cause 异常原因
     */
    public BusinessException(final String message, final Throwable cause) {
        super(message, cause);
        this.code = Constants.DEFAULT_ERROR_CODE;
    }

    /**
     * 构造函数.
     *
     * @param code 异常代码
     * @param message 异常消息
     * @param cause 异常原因
     */
    public BusinessException(final Integer code, final String message, final Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
