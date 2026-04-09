package com.ai.cloud.workflow.service;

import java.util.Map;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.api.dto.ProcessInstanceUpdateContext;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;

/**
 * 工作流核心服务接口 定义流程启动、审批、回退、终止等核心操作
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface WorkflowCoreService {

    /**
     * 启动流程实例 根据流程定义KEY启动一个新的流程实例，并设置初始变量
     *
     * @param request 启动流程请求对象
     * @return 流程实例ID
     */
    String initiateProcess(InitiateProcessRequest request);

    /**
     * 审批任务 - 同意 处理用户对任务的同意操作，完成任务并推进流程
     *
     * @param request 审批任务请求对象
     */
    void approveTask(ApproveTaskRequest request);

    /**
     * 审批任务 - 拒绝 处理用户对任务的拒绝操作，可能终止流程或退回上一节点
     *
     * @param request 拒绝任务请求对象
     */
    void rejectTask(RejectTaskRequest request);

    /**
     * 会签任务 处理多人同时审批同一任务的情况，需达到指定人数的同意才能通过
     *
     * @param request 会签任务请求对象
     */
    void cosignTask(ApproveTaskRequest request);

    /**
     * 回退流程 将流程实例回退到指定节点，通常用于修正错误或重新审批
     *
     * @param request 回退流程请求对象
     */
    void rollbackProcess(RollbackProcessRequest request);

    /**
     * 终止流程 强制终止流程实例，不再继续执行后续节点
     *
     * @param request 终止流程请求对象
     */
    void terminateProcess(TerminateProcessRequest request);

    /**
     * 获取流程实例详情 根据流程实例ID获取完整的流程实例信息
     *
     * @param processInstanceId 流程实例ID
     * @return 流程实例详情
     */
    WfProcessInstancesView getProcessInstanceDetail(String processInstanceId);

    /**
     * 获取流程变量 获取指定流程实例的变量信息
     *
     * @param processInstanceId 流程实例ID
     * @return 流程变量映射
     */
    Map<String, Object> getProcessVariables(String processInstanceId);

    /**
     * 设置流程变量 为指定流程实例设置变量
     *
     * @param processInstanceId 流程实例ID
     * @param variables 变量映射
     */
    void setProcessVariables(String processInstanceId, Map<String, Object> variables);

    /**
     * 记录审批操作 在审批操作完成后记录审批日志
     *
     * @param context 审批操作上下文
     */
    void recordApprovalAction(ApprovalActionContext context);

    /**
     * 更新流程实例视图 更新流程实例视图表中的相关信息
     *
     * @param processInstanceId 流程实例ID
     * @param context 更新上下文
     */
    void updateProcessInstanceView(String processInstanceId, ProcessInstanceUpdateContext context);

    /**
     * 转办任务 将任务转办给其他用户处理
     *
     * @param taskId 任务ID
     * @param targetUserId 目标用户ID
     */
    void transferTask(String taskId, Long targetUserId);
}
