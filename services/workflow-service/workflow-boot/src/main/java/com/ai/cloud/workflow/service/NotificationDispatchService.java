package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

/**
 * 通知分发调度服务 (V2.0 骨架版)
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-05-03
 */
@Slf4j
@Service
public class NotificationDispatchService {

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
        // 待实现
    }
}
