package com.ai.cloud.common.api.result;

import java.io.Serializable;

import com.ai.cloud.common.api.code.CommonResponseCode;
import com.ai.cloud.common.api.code.IResponseCode;

/**
 * 统一响应结果封装
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class ApiResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public ApiResult() {
        this.timestamp = System.currentTimeMillis();
    }

    public ApiResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> ApiResult<T> success() {
        return new ApiResult<>(
                CommonResponseCode.SUCCESS.getCode(),
                CommonResponseCode.SUCCESS.getMessage(),
                null);
    }

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(
                CommonResponseCode.SUCCESS.getCode(),
                CommonResponseCode.SUCCESS.getMessage(),
                data);
    }

    public static <T> ApiResult<T> success(String message, T data) {
        return new ApiResult<>(CommonResponseCode.SUCCESS.getCode(), message, data);
    }

    public static <T> ApiResult<T> error(IResponseCode responseCode) {
        return new ApiResult<>(responseCode.getCode(), responseCode.getMessage(), null);
    }

    public static <T> ApiResult<T> error(IResponseCode responseCode, String message) {
        return new ApiResult<>(responseCode.getCode(), message, null);
    }

    public static <T> ApiResult<T> error(int code, String message) {
        return new ApiResult<>(code, message, null);
    }

    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(CommonResponseCode.INTERNAL_SERVER_ERROR.getCode(), message, null);
    }

    public boolean isSuccess() {
        return this.code == CommonResponseCode.SUCCESS.getCode();
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
