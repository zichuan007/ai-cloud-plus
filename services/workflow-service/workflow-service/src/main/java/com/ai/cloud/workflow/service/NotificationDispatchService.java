package com.ai.cloud.workflow.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;

import com.ai.cloud.common.core.enums.ChannelEnum;
import com.ai.cloud.workflow.dao.entity.WfNotifyChannel;
import com.ai.cloud.workflow.dao.mapper.WfNotifyChannelMapper;
import com.ai.cloud.workflow.service.notification.NotificationChannel;
import com.ai.cloud.workflow.service.notification.NotificationResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通知分发调度服务 负责并行发送多渠道通知，并记录发送结果
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-11
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationDispatchService {
    private final Map<String, NotificationChannel> channelMap;
    private final Optional<WfNotifyChannelMapper> channelMapper;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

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

            // 强制从数据库加载配置，不再使用传入配置或 application.yml
            Map<String, Object> config = loadChannelConfigFromDb(channelCode);

            // 如果数据库中未配置，直接报错并跳过
            if (config == null || config.isEmpty()) {
                log.error(
                        "❌ 渠道 [{}] 配置缺失：请在数据库 wf_notify_channel 表中配置 config_json 并启用 (enabled=1)",
                        channelCode);
                continue;
            }

            // 自动注入跳转链接 (针对钉钉和飞书渠道)
            ChannelEnum channelEnum = ChannelEnum.getByCode(channelCode);
            if ((channelEnum == ChannelEnum.DINGTALK || channelEnum == ChannelEnum.FEISHU)
                    && taskId != null
                    && !taskId.isEmpty()) {
                String approvalUrl = frontendUrl + "/workflow/approval?taskId=" + taskId;
                config.put("url", approvalUrl);
                config.put("pc_url", approvalUrl);
                log.debug("{} 渠道自动注入跳转链接: {}", channelCode, approvalUrl);
            }

            // 创建 final 引用供 Lambda 使用
            final Map<String, Object> finalConfig = new HashMap<>(config);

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
                                        finalConfig);
                            });
            futures.add(future);
        }

        // 等待所有发送完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    /** 从数据库加载渠道配置 */
    private Map<String, Object> loadChannelConfigFromDb(String channelCode) {
        if (channelMapper.isEmpty()) {
            return null;
        }

        try {
            WfNotifyChannel channelEntity =
                    channelMapper
                            .get()
                            .selectOne(
                                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<
                                                    WfNotifyChannel>()
                                            .eq("channel_code", channelCode)
                                            .eq("enabled", 1));

            if (channelEntity != null && channelEntity.getConfigJson() != null) {
                log.debug("从数据库加载渠道配置: channelCode={}", channelCode);
                return JSON.parseObject(channelEntity.getConfigJson(), Map.class);
            }
        } catch (Exception e) {
            log.error("从数据库加载渠道配置失败: channelCode={}", channelCode, e);
        }

        return null;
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
