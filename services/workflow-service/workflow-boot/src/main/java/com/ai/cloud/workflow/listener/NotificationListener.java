package com.ai.cloud.workflow.listener;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ai.cloud.common.core.enums.ChannelEnum;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.client.IRbacUserClient;
import com.ai.cloud.workflow.api.dto.RbacUserDto;
import com.ai.cloud.workflow.event.ProcessCompletedEvent;
import com.ai.cloud.workflow.event.TaskCreatedEvent;
import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
import com.ai.cloud.workflow.interceptor.ProcessTaskInterceptorRegistry;
import com.ai.cloud.workflow.interceptor.TaskContext;
import com.ai.cloud.workflow.service.NotificationDispatchService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通知监听器 职责：监听任务创建、流程完成事件，发送多渠道通知，并触发流程拦截器
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationDispatchService notificationDispatchService;
    private final ProcessEngineGateway gateway;
    private final IRbacUserClient rbacUserClient;
    private final ProcessTaskInterceptorRegistry interceptorRegistry;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskCreated(TaskCreatedEvent event) {
        log.debug("处理任务创建事件 (通知): taskId={}", event.getTaskId());

        // 触发流程拦截器
        try {
            TaskContext context =
                    TaskContext.builder()
                            .taskId(event.getTaskId())
                            .taskDefinitionKey(event.getTaskDefinitionKey())
                            .taskName(event.getTaskName())
                            .processInstanceId(event.getProcessInstanceId())
                            .processDefinitionKey(event.getProcessDefinitionKey())
                            .assignee(event.getAssignee())
                            .build();
            interceptorRegistry.executeOnTaskCreate(context);
        } catch (Exception e) {
            log.error("流程拦截器执行失败: processDefKey={}", event.getProcessDefinitionKey(), e);
        }

        if (event.getAssignee() != null) {
            sendTaskNotification(
                    event.getProcessInstanceId(),
                    event.getTaskId(),
                    event.getTaskName(),
                    event.getAssignee(),
                    "TASK_CREATED",
                    "您有待审批任务");
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProcessCompleted(ProcessCompletedEvent event) {
        log.debug("处理流程完成事件 (通知): processInstanceId={}", event.getProcessInstanceId());

        sendProcessCompletedNotification(event.getProcessInstanceId());
    }

    /** 发送任务通知 */
    private void sendTaskNotification(
            String processInstanceId,
            String taskId,
            String taskName,
            String receiverId,
            String eventType,
            String title) {
        try {
            String initiatorName = getInitiatorName(processInstanceId);
            String content =
                    String.format(
                            "【%s】%n流程：%s%n节点：%s%n发起人：%s%n请及时处理",
                            title, processInstanceId, taskName, initiatorName);

            List<String> allChannels =
                    Arrays.stream(ChannelEnum.values())
                            .map(ChannelEnum::getCode)
                            .collect(Collectors.toList());

            notificationDispatchService.dispatchNotification(
                    processInstanceId,
                    taskId,
                    eventType,
                    receiverId,
                    getUserNameById(receiverId),
                    title,
                    content,
                    allChannels,
                    java.util.Collections.emptyMap());
        } catch (Exception e) {
            log.error("发送任务通知失败: taskId={}, receiverId={}", taskId, receiverId, e);
        }
    }

    /** 流程完成通知发起人 */
    private void sendProcessCompletedNotification(String processInstanceId) {
        try {
            Long initiatorId = getInitiatorId(processInstanceId);
            if (initiatorId == null) {
                return;
            }
            String initiatorName = getInitiatorName(processInstanceId);

            String content = String.format("【流程已完结】%n流程实例：%s%n结果：已通过%n感谢您的使用", processInstanceId);

            List<String> allChannels =
                    Arrays.stream(ChannelEnum.values())
                            .map(ChannelEnum::getCode)
                            .collect(Collectors.toList());

            notificationDispatchService.dispatchNotification(
                    processInstanceId,
                    null,
                    "PROCESS_COMPLETED",
                    initiatorId.toString(),
                    initiatorName,
                    "流程已完结",
                    content,
                    allChannels,
                    java.util.Collections.emptyMap());
        } catch (Exception e) {
            log.error("发送流程完结通知失败: processInstanceId={}", processInstanceId, e);
        }
    }

    /** 根据用户ID获取用户名 */
    private String getUserNameById(String userId) {
        if (userId == null) {
            return "未知用户";
        }
        try {
            Long id = Long.valueOf(userId);
            EnhancedResult<RbacUserDto> result = rbacUserClient.getUserById(id);
            if (result != null && result.getData() != null) {
                return result.getData().getNickname() != null
                        ? result.getData().getNickname()
                        : result.getData().getUsername();
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败: userId={}", userId, e);
        }
        return "用户" + userId;
    }

    /** 根据流程实例ID获取发起人ID */
    private Long getInitiatorId(String processInstanceId) {
        if (processInstanceId == null) {
            return null;
        }
        try {
            Map<String, Object> variables = gateway.getProcessVariables(processInstanceId);
            Object initiatorId = variables.get("initiatorId");
            if (initiatorId != null) {
                return Long.valueOf(initiatorId.toString());
            }
            return null;
        } catch (Exception e) {
            log.warn("获取发起人ID失败: processInstanceId={}", processInstanceId, e);
            return null;
        }
    }

    /** 根据流程实例ID获取发起人姓名 */
    private String getInitiatorName(String processInstanceId) {
        if (processInstanceId == null) {
            return "未知发起人";
        }
        try {
            Map<String, Object> variables = gateway.getProcessVariables(processInstanceId);
            Object initiatorName = variables.get("initiatorName");
            if (initiatorName != null) {
                return initiatorName.toString();
            }
            Long initiatorId = getInitiatorId(processInstanceId);
            if (initiatorId != null) {
                return getUserNameById(initiatorId.toString());
            }
        } catch (Exception e) {
            log.warn("获取发起人姓名失败: processInstanceId={}", processInstanceId, e);
        }
        return "发起人";
    }
}
