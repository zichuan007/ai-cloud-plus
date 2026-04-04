package com.ai.cloud.common.core.controller;

import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.Result;

/** 基础控制器类 */
@RestController
public class BaseController {

    protected <T> Result<T> success() {
        return Result.success(null);
    }

    protected <T> Result<T> success(T data) {
        return Result.success(data);
    }

    protected <T> Result<T> success(String msg) {
        return Result.success(msg, null);
    }

    protected <T> Result<T> success(String msg, T data) {
        return Result.success(msg, data);
    }

    protected <T> Result<T> error() {
        return Result.error("操作失败");
    }

    protected <T> Result<T> error(String msg) {
        return Result.error(msg);
    }

    protected <T> Result<T> error(Integer code, String msg) {
        return Result.error(code, msg);
    }
}
