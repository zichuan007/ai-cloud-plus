package com.ai.cloud.workflow.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通知分发调度服务 负责并行发送多渠道通知，并记录发送结果
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationDispatchService {

    private final Map<String, NotificationChannel> channelMap;

    /**
     * 并行发送多渠道通知
     *
     * @param processInstanceId 流程实例 ID
     * @param taskId 任务 ID（可选）
     * @param eventType 事件类型
     * @param receiverId 接收人 ID
     * @param receiverName 接收人姓名
     * @param title 消息标题
     * @param content 消息内容
     * @param channelCodes 渠道编码列表
     * @param channelConfigs 渠道配置 Map（key: channelCode, value: config Map）
     */
    public void dispatchNotification(
            String processInstanceId,
            String taskId,
            String eventType,
            String receiverId,
            String receiverName,
            String title,
            String content,
            List<String> channelCodes,
            Map<String, Map<String, Object>> channelConfigs) {

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (String channelCode : channelCodes) {
            NotificationChannel channel = channelMap.get(channelCode);
            if (channel == null) {
                log.warn("未找到通知渠道: {}", channelCode);
                continue;
            }

            Map<String, Object> config =
                    channelConfigs.getOrDefault(channelCode, Collections.emptyMap());

            // 异步发送
            CompletableFuture<Void> future =
                    CompletableFuture.runAsync(
                            () -> {
                                sendWithLog(
                                        processInstanceId,
                                        taskId,
                                        eventType,
                                        receiverId,
                                        receiverName,
                                        title,
                                        content,
                                        channel,
                                        config);
                            });
            futures.add(future);
        }

        // 等待所有发送完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    private void sendWithLog(
            String processInstanceId,
            String taskId,
            String eventType,
            String receiverId,
            String receiverName,
            String title,
            String content,
            NotificationChannel channel,
            Map<String, Object> config) {

        log.info(
                "开始发送通知: channel={}, receiver={}, eventType={}",
                channel.getChannelCode(),
                receiverId,
                eventType);

        try {
            NotificationResult result = channel.send(receiverId, title, content, config);

            if (result.isSuccess()) {
                log.info("通知发送成功: channel={}, receiver={}", channel.getChannelCode(), receiverId);
            } else {
                log.error(
                        "通知发送失败: channel={}, receiver={}, error={}",
                        channel.getChannelCode(),
                        receiverId,
                        result.getErrorMessage());
            }
        } catch (Exception e) {
            log.error("通知发送异常: channel={}, receiver={}", channel.getChannelCode(), receiverId, e);
        }
    }
}
