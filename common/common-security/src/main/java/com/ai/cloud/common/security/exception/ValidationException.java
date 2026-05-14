package com.ai.cloud.common.security.exception;

import com.ai.cloud.common.core.exception.BusinessException;

/** 验证异常类 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(400, message);
    }

    public ValidationException(String message, Throwable cause) {
        super(400, message, cause);
    }
}
