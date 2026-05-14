package com.ai.cloud.workflow.listener;

import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * 统一待办审批回调消费者 监听外部系统审批完成后的确认消息 (可选)
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Slf4j
@Component
public class UnifiedTaskCallbackConsumer {

    /** 监听外部系统审批确认消息 Topic: workflow.task.approved.confirm */
    @KafkaListener(topics = "workflow.task.approved.confirm", groupId = "workflow-service-group")
    public void onApprovalConfirm(Map<String, Object> message) {
        String bizTaskId = (String) message.get("bizTaskId");
        String appCode = (String) message.get("appCode");
        String status = (String) message.get("status");

        log.info("收到外部系统审批确认: appCode={}, bizTaskId={}, status={}", appCode, bizTaskId, status);

        // 这里可以根据外部系统的确认更新本地状态 (例如标记为 SYNCED)
        // 或者处理外部系统返回的错误信息
    }
}
