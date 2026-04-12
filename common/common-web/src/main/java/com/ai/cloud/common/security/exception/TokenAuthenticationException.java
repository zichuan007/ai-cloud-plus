package com.ai.cloud.common.security.exception;

import com.ai.cloud.common.core.exception.BusinessException;

/** Token认证异常类 */
public class TokenAuthenticationException extends BusinessException {

    public TokenAuthenticationException(String message) {
        super(401, message);
    }

    public TokenAuthenticationException(String message, Throwable cause) {
        super(401, message, cause);
    }
}
