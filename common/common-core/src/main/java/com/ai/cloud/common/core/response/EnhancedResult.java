package com.ai.cloud.common.core.response;

import java.time.LocalDateTime;
import java.util.List;

import com.ai.cloud.common.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 增强版统一响应结果封装. 提供完整功能：状态码、消息、数据、时间戳、请求ID、分页信息. 作为项目唯一响应封装类，替代 Result/SingleResponse/MultiResponse.
 *
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnhancedResult<T> {

    private static final int SUCCESS_CODE = Constants.SUCCESS_CODE;
    private static final int BAD_REQUEST_CODE = Constants.BAD_REQUEST_CODE;
    private static final int UNAUTHORIZED_CODE = Constants.UNAUTHORIZED_CODE;
    private static final int FORBIDDEN_CODE = Constants.FORBIDDEN_CODE;
    private static final int NOT_FOUND_CODE = Constants.NOT_FOUND_CODE;
    private static final int ERROR_CODE = Constants.ERROR_CODE;

    /**
     * 响应码
     */
    private int code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * 请求ID，用于追踪
     */
    private String requestId;

    /**
     * 分页信息（仅列表/分页接口返回）
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private PageInfo page;

    /**
     * 成功响应.
     *
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> success(final T data) {

        return new EnhancedResult<>(SUCCESS_CODE, "success", data, LocalDateTime.now(), null, null);
    }

    /**
     * 成功响应.
     *
     * @param message 响应消息
     * @param data    响应数据
     * @param <T>     响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> success(final String message, final T data) {

        return new EnhancedResult<>(SUCCESS_CODE, message, data, LocalDateTime.now(), null, null);
    }

    /**
     * 成功响应.
     *
     * @param message   响应消息
     * @param data      响应数据
     * @param requestId 请求ID
     * @param <T>       响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> success(
            final String message, final T data, final String requestId) {

        return new EnhancedResult<>(
                SUCCESS_CODE, message, data, LocalDateTime.now(), requestId, null);
    }

    /**
     * 成功响应（带分页）.
     *
     * @param data 响应数据
     * @param page 分页信息
     * @param <T>  响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> success(final T data, final PageInfo page) {

        return new EnhancedResult<>(SUCCESS_CODE, "success", data, LocalDateTime.now(), null, page);
    }

    /**
     * 成功响应（带分页，从 IPage 参数构建）.
     *
     * @param data    数据列表
     * @param total   总记录数
     * @param size    每页大小
     * @param current 当前页码
     * @param <T>     响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<List<T>> successPage(
            final List<T> data, final long total, final int size, final int current) {

        PageInfo pageInfo =
                new PageInfo(
                        total,
                        size,
                        current,
                        size > 0 ? (long) Math.ceil((double) total / size) : 0);
        return new EnhancedResult<>(
                SUCCESS_CODE, "success", data, LocalDateTime.now(), null, pageInfo);
    }

    /**
     * 错误响应.
     *
     * @param message 响应消息
     * @param <T>     响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> error(final String message) {

        return new EnhancedResult<>(ERROR_CODE, message, null, LocalDateTime.now(), null, null);
    }

    /**
     * 错误响应.
     *
     * @param code    响应码
     * @param message 响应消息
     * @param <T>     响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> error(final int code, final String message) {

        return new EnhancedResult<>(code, message, null, LocalDateTime.now(), null, null);
    }

    /**
     * 错误响应.
     *
     * @param code      响应码
     * @param message   响应消息
     * @param requestId 请求ID
     * @param <T>       响应数据类型
     * @return 响应结果
     */
    public static <T> EnhancedResult<T> error(
            final int code, final String message, final String requestId) {

        return new EnhancedResult<>(code, message, null, LocalDateTime.now(), requestId, null);
    }

    /**
     * 特定错误类型-错误请求
     */
    public static <T> EnhancedResult<T> badRequest(final String message) {

        return new EnhancedResult<>(
                BAD_REQUEST_CODE, message, null, LocalDateTime.now(), null, null);
    }

    /**
     * 特定错误类型-未授权
     */
    public static <T> EnhancedResult<T> unauthorized(final String message) {

        return new EnhancedResult<>(
                UNAUTHORIZED_CODE, message, null, LocalDateTime.now(), null, null);
    }

    /**
     * 特定错误类型-禁止访问
     */
    public static <T> EnhancedResult<T> forbidden(final String message) {

        return new EnhancedResult<>(FORBIDDEN_CODE, message, null, LocalDateTime.now(), null, null);
    }

    /**
     * 特定错误类型-未找到
     */
    public static <T> EnhancedResult<T> notFound(final String message) {

        return new EnhancedResult<>(NOT_FOUND_CODE, message, null, LocalDateTime.now(), null, null);
    }

    /**
     * 判断响应是否成功
     */
    public boolean isSuccess() {

        return code >= Constants.SUCCESS_CODE && code < Constants.REDIRECT_CODE;
    }

    /**
     * 通用响应构建方法
     */
    public static <T> EnhancedResult<T> of(final int code, final String message, final T data) {

        return new EnhancedResult<>(code, message, data, LocalDateTime.now(), null, null);
    }

    /**
     * 通用响应构建方法（带请求ID）
     */
    public static <T> EnhancedResult<T> of(
            final int code, final String message, final T data, final String requestId) {

        return new EnhancedResult<>(code, message, data, LocalDateTime.now(), requestId, null);
    }

    /**
     * 分页信息内部类.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageInfo {

        /**
         * 总记录数
         */
        private long total;

        /**
         * 每页大小
         */
        private int size;

        /**
         * 当前页码
         */
        private int current;

        /**
         * 总页数
         */
        private long pages;

    }

}
