package com.ai.cloud.workflow.service.notification;

import java.util.Map;

/**
 * 通知渠道策略接口 所有第三方通知渠道（飞书、钉钉、企微等）必须实现此接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public interface NotificationChannel {

    /**
     * 获取渠道唯一编码
     *
     * @return 渠道编码，如 feishu, dingtalk, wechat_work
     */
    String getChannelCode();

    /**
     * 发送通知消息
     *
     * @param receiverId 接收人标识（用户ID/手机号/openId等）
     * @param title 消息标题
     * @param content 消息内容
     * @param config 渠道配置参数（从数据库读取的 JSON 解析后传入）
     * @return 发送结果
     */
    NotificationResult send(
            String receiverId, String title, String content, Map<String, Object> config);

    /**
     * 验证渠道配置是否有效
     *
     * @param config 渠道配置参数
     * @return 是否有效
     */
    boolean validateConfig(Map<String, Object> config);
}
