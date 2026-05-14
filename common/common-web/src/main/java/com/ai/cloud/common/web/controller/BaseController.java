package com.ai.cloud.common.web.controller;

import java.util.List;

import com.ai.cloud.common.core.response.EnhancedResult;

/**
 * 基础控制器类 提供统一的响应封装方法
 *
 * @author libin
 * @version V2.0
 * @since 2026-05-14
 */
public abstract class BaseController {

    protected <T> EnhancedResult<T> success() {
        return EnhancedResult.success(null);
    }

    protected <T> EnhancedResult<T> success(final T data) {
        return EnhancedResult.success(data);
    }

    protected <T> EnhancedResult<T> success(final String msg) {
        return EnhancedResult.success(msg, (T) null);
    }

    protected <T> EnhancedResult<T> success(final String msg, final T data) {
        return EnhancedResult.success(msg, data);
    }

    protected <T> EnhancedResult<List<T>> successPage(
            final List<T> data, final long total, final int size, final int current) {
        return EnhancedResult.successPage(data, total, size, current);
    }

    protected <T> EnhancedResult<T> error() {
        return EnhancedResult.error("操作失败");
    }

    protected <T> EnhancedResult<T> error(final String msg) {
        return EnhancedResult.error(msg);
    }

    protected <T> EnhancedResult<T> error(final Integer code, final String msg) {
        return EnhancedResult.error(code, msg);
    }
}
