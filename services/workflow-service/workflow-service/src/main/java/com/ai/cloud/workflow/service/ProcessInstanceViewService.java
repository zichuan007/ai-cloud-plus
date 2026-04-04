package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;

/**
 * 流程实例视图服务接口 提供流程实例视图查询等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface ProcessInstanceViewService {

    /**
     * 根据条件查询流程实例视图列表
     *
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @param processDefinitionKey 流程定义Key
     * @param status 状态
     * @return 流程实例视图列表
     */
    List<WfProcessInstancesView> queryProcessInstances(
            Long userId, Long tenantId, String processDefinitionKey, String status);

    /**
     * 根据流程实例ID查询流程实例视图
     *
     * @param processInstanceId 流程实例ID
     * @return 流程实例视图
     */
    WfProcessInstancesView getByProcessInstanceId(String processInstanceId);

    /**
     * 更新流程实例状态
     *
     * @param context 更新上下文
     * @return 是否成功
     */
    boolean updateProcessInstanceStatus(ProcessInstanceUpdateContext context);

    /**
     * 更新流程实例视图
     *
     * @param processInstanceId 流程实例ID
     * @param context 更新上下文
     */
    void updateProcessInstanceView(String processInstanceId, ProcessInstanceUpdateContext context);

    /**
     * 根据ID获取流程实例视图
     *
     * @param processInstanceId 流程实例ID
     * @return 流程实例视图
     */
    WfProcessInstancesView getProcessInstanceViewById(String processInstanceId);

    /**
     * 根据发起人获取流程实例视图列表
     *
     * @param initiatorId 发起人ID
     * @param tenantId 租户ID
     * @return 流程实例视图列表
     */
    List<WfProcessInstancesView> getProcessInstanceViewsByInitiator(
            Long initiatorId, Long tenantId);

    /**
     * 根据审批人获取待审批流程实例视图列表
     *
     * @param approverId 审批人ID
     * @param tenantId 租户ID
     * @return 流程实例视图列表
     */
    List<WfProcessInstancesView> getPendingProcessInstanceViewsByApprover(
            Long approverId, Long tenantId);

    /**
     * 完成流程实例视图
     *
     * @param processInstanceId 流程实例ID
     * @param context 完成上下文
     */
    void completeProcessInstanceView(
            String processInstanceId,
            com.ai.cloud.workflow.api.dto.ProcessInstanceCompletionContext context);
}
