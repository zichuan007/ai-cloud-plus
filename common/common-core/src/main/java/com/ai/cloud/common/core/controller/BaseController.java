package com.ai.cloud.common.core.controller;

import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.Result;

/**
 * 基础控制器类.
 */
@RestController
public abstract class BaseController {

    /**
     * 成功响应.
     *
     * @param <T> 泛型类型
     * @return Result<T>
     */
    protected <T> Result<T> success() {

        return Result.success(null);
    }

    /**
     * 成功响应.
     *
     * @param <T>  泛型类型
     * @param data 数据
     * @return Result<T>
     */
    protected <T> Result<T> success(final T data) {

        return Result.success(data);
    }

    /**
     * 成功响应.
     *
     * @param <T> 泛型类型
     * @param msg 消息
     * @return Result<T>
     */
    protected <T> Result<T> success(final String msg) {

        return Result.success(msg, null);
    }

    /**
     * 成功响应.
     *
     * @param <T>  泛型类型
     * @param msg  消息
     * @param data 数据
     * @return Result<T>
     */
    protected <T> Result<T> success(final String msg, final T data) {

        return Result.success(msg, data);
    }

    /**
     * 错误响应.
     *
     * @param <T> 泛型类型
     * @return Result<T>
     */
    protected <T> Result<T> error() {

        return Result.error("操作失败");
    }

    /**
     * 错误响应.
     *
     * @param <T> 泛型类型
     * @param msg 消息
     * @return Result<T>
     */
    protected <T> Result<T> error(final String msg) {

        return Result.error(msg);
    }

    /**
     * 错误响应.
     *
     * @param <T>  泛型类型
     * @param code 状态码
     * @param msg  消息
     * @return Result<T>
     */
    protected <T> Result<T> error(final Integer code, final String msg) {

        return Result.error(code, msg);
    }

}
