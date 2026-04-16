package com.ai.cloud.workflow.service;

import java.util.Map;

import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEventListener;
import org.flowable.engine.RuntimeService;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.client.IRbacUserClient;
import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceCompletionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.dto.RbacUserDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流事件监听器 监听流程和任务相关的事件，用于更新流程实例视图和记录审批日志
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowEventListener implements FlowableEventListener {

    private final ProcessInstanceViewService processInstanceViewService;
    private final ApprovalRecordService approvalRecordService;
    private final NotificationDispatchService notificationDispatchService;
    private final RuntimeService runtimeService;
    private final IRbacUserClient rbacUserClient;

    @Override
    public void onEvent(FlowableEvent event) {

        try {
            log.debug("收到流程事件: 类型={}, 流程实例ID={}", event.getType(), getProcessInstanceId(event));

            String eventType = event.getType().name();

            if ("PROCESS_STARTED".equals(eventType)) {
                handleProcessStarted(event);
            } else if ("TASK_CREATED".equals(eventType)) {
                handleTaskCreated(event);
            } else if ("TASK_ASSIGNED".equals(eventType)) {
                handleTaskAssigned(event);
            } else if ("TASK_COMPLETED".equals(eventType)) {
                handleTaskCompleted(event);
            } else if ("PROCESS_COMPLETED".equals(eventType)) {
                handleProcessCompleted(event);
            } else if ("ENTITY_CREATED".equals(eventType)) {
                handleEntityCreated(event);
            } else if ("ENTITY_UPDATED".equals(eventType)) {
                handleEntityUpdated(event);
            } else {
                log.debug("忽略事件类型: {}", event.getType());
            }
        } catch (Exception e) {
            log.error("处理流程事件失败: 事件类型={}, 错误={}", event.getType(), e.getMessage(), e);
        }
    }

    @Override
    public boolean isFailOnException() {
        // 设置为false，避免事件处理失败影响流程执行
        return false;
    }

    @Override
    public boolean isFireOnTransactionLifecycleEvent() {

        return false;
    }

    @Override
    public String getOnTransaction() {

        return null;
    }

    /** 处理流程启动事件 */
    private void handleProcessStarted(FlowableEvent event) {

        log.info("处理流程启动事件: 流程实例ID={}", getProcessInstanceId(event));

        // 此时流程实例信息已经创建，可以更新流程实例视图
        // 在流程启动时，流程实例视图应该已经被创建
        // 这里主要是更新一些额外的流程上下文信息
        String processInstanceId = getProcessInstanceId(event);
        log.debug("流程启动事件处理完成: 流程实例ID={}", processInstanceId);
    }

    /** 处理任务创建事件 */
    private void handleTaskCreated(FlowableEvent event) {

        log.info("处理任务创建事件: 任务ID={}", getTaskId(event));

        try {
            // 获取任务信息
            if (event instanceof FlowableEntityEvent) {
                Object entity = ((FlowableEntityEvent) event).getEntity();
                if (entity instanceof org.flowable.task.api.Task) {
                    org.flowable.task.api.Task task = (org.flowable.task.api.Task) entity;

                    // 更新流程实例视图中的当前任务信息
                    processInstanceViewService.updateProcessInstanceView(
                            task.getProcessInstanceId(),
                            ProcessInstanceUpdateContext.builder()
                                    .currentTaskId(task.getId())
                                    .currentTaskName(task.getName())
                                    .status("RUNNING")
                                    .build());

                    log.debug("任务创建事件处理完成: 任务ID={}", task.getId());
                }
            }
        } catch (Exception e) {
            log.error("处理任务创建事件失败: 错误={}", e.getMessage(), e);
        }
    }

    /** 处理任务分配事件 */
    private void handleTaskAssigned(FlowableEvent event) {

        log.info("处理任务分配事件: 任务ID={}", getTaskId(event));

        try {
            // 获取任务信息
            if (event instanceof FlowableEntityEvent) {
                Object entity = ((FlowableEntityEvent) event).getEntity();
                if (entity instanceof org.flowable.task.api.Task) {
                    org.flowable.task.api.Task task = (org.flowable.task.api.Task) entity;

                    // 获取任务分配的用户信息
                    String assignee = task.getAssignee();
                    if (assignee != null) {
                        // 更新流程实例视图中的当前审批人信息
                        processInstanceViewService.updateProcessInstanceView(
                                task.getProcessInstanceId(),
                                ProcessInstanceUpdateContext.builder()
                                        .currentTaskId(task.getId())
                                        .currentTaskName(task.getName())
                                        .currentAssigneeIds(assignee)
                                        .currentAssigneeNames(getUserNameById(assignee))
                                        .status("RUNNING")
                                        .build());

                        // 通知审批人有新任务
                        sendTaskNotification(task, assignee, "TASK_ASSIGNED", "您有待审批任务");
                    }

                    log.debug("任务分配事件处理完成: 任务ID={}, 分配给={}", task.getId(), assignee);
                }
            }
        } catch (Exception e) {
            log.error("处理任务分配事件失败: 错误={}", e.getMessage(), e);
        }
    }

    /** 发送任务通知 */
    private void sendTaskNotification(
            org.flowable.task.api.Task task, String receiverId, String eventType, String title) {
        try {
            Long initiatorId = getInitiatorId(task.getProcessInstanceId());
            String initiatorName = getInitiatorName(task.getProcessInstanceId());

            String content =
                    String.format(
                            "【%s】%n流程：%s%n节点：%s%n发起人：%s%n请及时处理",
                            title, task.getProcessInstanceId(), task.getName(), initiatorName);

            notificationDispatchService.dispatchNotification(
                    task.getProcessInstanceId(),
                    task.getId(),
                    eventType,
                    receiverId,
                    getUserNameById(receiverId),
                    title,
                    content,
                    java.util.Arrays.asList("feishu", "dingtalk", "wechat_work"),
                    java.util.Collections.emptyMap());
        } catch (Exception e) {
            log.error("发送任务通知失败: taskId={}, receiverId={}", task.getId(), receiverId, e);
        }
    }

    /** 审批通过通知发起人 */
    private void sendApprovalNotification(
            HistoricTaskInstance task, String eventType, String title) {
        try {
            Long initiatorId = getInitiatorId(task.getProcessInstanceId());
            if (initiatorId == null) {
                return;
            }
            String initiatorName = getInitiatorName(task.getProcessInstanceId());
            String approverName = getUserNameById(task.getAssignee());

            String content =
                    String.format(
                            "【%s】%n流程：%s%n节点：%s%n审批人：%s",
                            title, task.getProcessInstanceId(), task.getName(), approverName);

            notificationDispatchService.dispatchNotification(
                    task.getProcessInstanceId(),
                    task.getId(),
                    eventType,
                    initiatorId.toString(),
                    initiatorName,
                    title,
                    content,
                    java.util.Arrays.asList("feishu", "dingtalk", "wechat_work"),
                    java.util.Collections.emptyMap());
        } catch (Exception e) {
            log.error(
                    "发送审批通知失败: taskId={}, initiatorId={}",
                    task.getId(),
                    getInitiatorId(task.getProcessInstanceId()),
                    e);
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

            notificationDispatchService.dispatchNotification(
                    processInstanceId,
                    null,
                    "PROCESS_COMPLETED",
                    initiatorId.toString(),
                    initiatorName,
                    "流程已完结",
                    content,
                    java.util.Arrays.asList("feishu", "dingtalk", "wechat_work"),
                    java.util.Collections.emptyMap());
        } catch (Exception e) {
            log.error("发送流程完结通知失败: processInstanceId={}", processInstanceId, e);
        }
    }

    /** 处理任务完成事件 */
    private void handleTaskCompleted(FlowableEvent event) {

        log.info("处理任务完成事件: 任务ID={}", getTaskId(event));

        try {
            // 获取任务信息
            if (event instanceof FlowableEntityEvent) {
                Object entity = ((FlowableEntityEvent) event).getEntity();
                if (entity instanceof HistoricTaskInstance) {
                    HistoricTaskInstance task = (HistoricTaskInstance) entity;

                    // 记录审批操作日志
                    approvalRecordService.recordApprovalAction(
                            ApprovalActionContext.builder()
                                    .processInstanceId(task.getProcessInstanceId())
                                    .taskId(task.getId())
                                    .nodeId(task.getTaskDefinitionKey())
                                    .nodeName(task.getName())
                                    .initiatorId(getInitiatorId(task.getProcessInstanceId()))
                                    .initiatorName(getInitiatorName(task.getProcessInstanceId()))
                                    .approverId(
                                            task.getAssignee() != null
                                                    ? Long.valueOf(task.getAssignee())
                                                    : null)
                                    .approverName(getUserNameById(task.getAssignee()))
                                    .approvalAction("APPROVE") // 默认为批准，实际应从流程变量获取
                                    .approvalComment(task.getDescription())
                                    .approvalTime(
                                            task.getEndTime() != null
                                                    ? task.getEndTime()
                                                            .toInstant()
                                                            .atZone(
                                                                    java.time.ZoneId
                                                                            .systemDefault())
                                                            .toLocalDateTime()
                                                    : java.time.LocalDateTime.now())
                                    .previousTaskStatus("ASSIGNED")
                                    .currentTaskStatus("COMPLETED")
                                    .tenantId(1L) // 默认租户ID
                                    .build());

                    // 更新流程实例视图状态
                    processInstanceViewService.updateProcessInstanceView(
                            task.getProcessInstanceId(),
                            ProcessInstanceUpdateContext.builder()
                                    .currentTaskId(null) // 任务已完成，清空当前任务ID
                                    .currentTaskName(null)
                                    .status("RUNNING") // 流程仍在运行
                                    .build());

                    // 通知发起人任务已审批
                    sendApprovalNotification(task, "TASK_APPROVED", "您的审批已通过");

                    log.debug("任务完成事件处理完成: 任务ID={}", task.getId());
                }
            }
        } catch (Exception e) {
            log.error("处理任务完成事件失败: 错误={}", e.getMessage(), e);
        }
    }

    /** 处理流程完成事件 */
    private void handleProcessCompleted(FlowableEvent event) {

        log.info("处理流程完成事件: 流程实例ID={}", getProcessInstanceId(event));

        try {
            String processInstanceId = getProcessInstanceId(event);

            // 更新流程实例视图为已完成状态
            processInstanceViewService.completeProcessInstanceView(
                    processInstanceId,
                    ProcessInstanceCompletionContext.builder()
                            .processInstanceId(processInstanceId)
                            .endTime(java.time.LocalDateTime.now())
                            .completionResult("SUCCESS")
                            .build());

            // 通知发起人流程已完结
            sendProcessCompletedNotification(processInstanceId);

            log.debug("流程完成事件处理完成: 流程实例ID={}", processInstanceId);
        } catch (Exception e) {
            log.error("处理流程完成事件失败: 错误={}", e.getMessage(), e);
        }
    }

    /** 处理实体创建事件 */
    private void handleEntityCreated(FlowableEvent event) {

        if (event instanceof FlowableEntityEvent) {
            Object entity = ((FlowableEntityEvent) event).getEntity();
            log.debug(
                    "处理实体创建事件: 实体类型={}",
                    entity != null ? entity.getClass().getSimpleName() : "null");
        }
    }

    /** 处理实体更新事件 */
    private void handleEntityUpdated(FlowableEvent event) {

        if (event instanceof FlowableEntityEvent) {
            Object entity = ((FlowableEntityEvent) event).getEntity();
            log.debug(
                    "处理实体更新事件: 实体类型={}",
                    entity != null ? entity.getClass().getSimpleName() : "null");
        }
    }

    /** 获取流程实例ID */
    private String getProcessInstanceId(FlowableEvent event) {

        if (event instanceof FlowableEntityEvent) {
            Object entity = ((FlowableEntityEvent) event).getEntity();
            if (entity instanceof org.flowable.engine.runtime.ProcessInstance) {
                return ((org.flowable.engine.runtime.ProcessInstance) entity).getId();
            } else if (entity instanceof HistoricTaskInstance) {
                return ((HistoricTaskInstance) entity).getProcessInstanceId();
            } else if (entity instanceof org.flowable.task.api.Task) {
                return ((org.flowable.task.api.Task) entity).getProcessInstanceId();
            }
        }
        return null;
    }

    /** 获取任务ID */
    private String getTaskId(FlowableEvent event) {

        if (event instanceof FlowableEntityEvent) {
            Object entity = ((FlowableEntityEvent) event).getEntity();
            if (entity instanceof org.flowable.task.api.Task) {
                return ((org.flowable.task.api.Task) entity).getId();
            } else if (entity instanceof HistoricTaskInstance) {
                return ((HistoricTaskInstance) entity).getId();
            }
        }
        return null;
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
            Map<String, Object> variables = runtimeService.getVariables(processInstanceId);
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
            Map<String, Object> variables = runtimeService.getVariables(processInstanceId);
            Object initiatorName = variables.get("initiatorName");
            if (initiatorName != null) {
                return initiatorName.toString();
            }
            // 从发起人ID获取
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
