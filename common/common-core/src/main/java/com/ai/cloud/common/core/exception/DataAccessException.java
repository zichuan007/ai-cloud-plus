package com.ai.cloud.common.core.exception;

import lombok.Getter;
import lombok.Setter;

/** 数据访问异常类 */
@Getter
@Setter
public class DataAccessException extends RuntimeException {

    private Integer code;

    public DataAccessException(String message) {
        super(message);
        this.code = 500;
    }

    public DataAccessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
    }

    public DataAccessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
