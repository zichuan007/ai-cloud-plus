package com.ai.cloud.common.api.code;

/**
 * 统一响应码接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public interface IResponseCode {

    /**
     * 获取响应码
     *
     * @return 响应码
     */
    int getCode();

    /**
     * 获取响应消息
     *
     * @return 响应消息
     */
    String getMessage();
}
