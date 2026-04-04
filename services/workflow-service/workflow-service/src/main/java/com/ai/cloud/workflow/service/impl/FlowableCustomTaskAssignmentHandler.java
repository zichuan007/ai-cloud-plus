package com.ai.cloud.workflow.service.impl;

import java.util.Map;

import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.service.CustomTaskAssignmentHandler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Flowable工作流自定义任务分配处理器实现类 这个类实现Flowable的TaskAssignmentHandler接口，用于在流程启动时分配任务
 * 它将实际的分配逻辑委托给CustomTaskAssignmentHandler服务
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Component("flowableCustomTaskAssignmentHandler")
@RequiredArgsConstructor
public class FlowableCustomTaskAssignmentHandler implements TaskListener {

    private final CustomTaskAssignmentHandler customTaskAssignmentHandler;

    /**
     * 通知任务分配 根据流程定义、节点配置和业务数据，从RBAC系统获取合适的审批人
     *
     * @param delegateTask 任务委托对象
     */
    @Override
    public void notify(DelegateTask delegateTask) {

        log.info("Flowable任务分配处理器接收到分配请求: 任务ID={}", delegateTask.getId());

        // 从DelegateTask中提取所需信息
        String taskId = delegateTask.getId();
        String processInstanceId = delegateTask.getProcessInstanceId();
        String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
        Map<String, Object> businessData = delegateTask.getVariables();

        // 委托给具体的任务分配处理器
        customTaskAssignmentHandler.assignTask(
                taskId, processInstanceId, taskDefinitionKey, businessData);

        log.info("Flowable任务分配处理器完成分配: 任务ID={}", delegateTask.getId());
    }
}
