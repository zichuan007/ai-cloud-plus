package com.ai.cloud.common.core.controller;

import java.util.List;

import com.ai.cloud.common.core.response.EnhancedResult;

/** 基础控制器类. */
public abstract class BaseController {

    /**
     * 成功响应.
     *
     * @param <T> 泛型类型
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> success() {

        return EnhancedResult.success(null);
    }

    /**
     * 成功响应.
     *
     * @param <T> 泛型类型
     * @param data 数据
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> success(final T data) {

        return EnhancedResult.success(data);
    }

    /**
     * 成功响应.
     *
     * @param <T> 泛型类型
     * @param msg 消息
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> success(final String msg) {

        return EnhancedResult.success(msg, (T) null);
    }

    /**
     * 成功响应.
     *
     * @param <T> 泛型类型
     * @param msg 消息
     * @param data 数据
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> success(final String msg, final T data) {

        return EnhancedResult.success(msg, data);
    }

    /**
     * 成功响应（带分页）.
     *
     * @param data 数据列表
     * @param total 总记录数
     * @param size 每页大小
     * @param current 当前页码
     * @param <T> 泛型类型
     * @return EnhancedResult<List<T>>
     */
    protected <T> EnhancedResult<List<T>> successPage(
            final List<T> data, final long total, final int size, final int current) {

        return EnhancedResult.successPage(data, total, size, current);
    }

    /**
     * 错误响应.
     *
     * @param <T> 泛型类型
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> error() {

        return EnhancedResult.error("操作失败");
    }

    /**
     * 错误响应.
     *
     * @param <T> 泛型类型
     * @param msg 消息
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> error(final String msg) {

        return EnhancedResult.error(msg);
    }

    /**
     * 错误响应.
     *
     * @param <T> 泛型类型
     * @param code 状态码
     * @param msg 消息
     * @return EnhancedResult<T>
     */
    protected <T> EnhancedResult<T> error(final Integer code, final String msg) {

        return EnhancedResult.error(code, msg);
    }
}
