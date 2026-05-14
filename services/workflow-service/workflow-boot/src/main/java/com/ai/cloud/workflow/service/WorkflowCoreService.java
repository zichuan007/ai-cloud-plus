package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import com.ai.cloud.workflow.api.vo.AddSignerRequest;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.DelegateTaskRequest;
import com.ai.cloud.workflow.api.vo.JumpProcessRequest;
import com.ai.cloud.workflow.api.vo.RecallProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstance;

/**
 * 工作流核心服务接口 提供高级流程操作（撤回/委派/加签/跳转/挂起）
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02
 */
public interface WorkflowCoreService {

    /**
     * 撤回流程 发起人发现填错，在下一节点审批前撤回修改
     *
     * @param request 撤回请求
     */
    void recallProcess(RecallProcessRequest request);

    /**
     * 委派任务 审批人临时授权他人代为审批，完成后自动回归
     *
     * @param request 委派请求
     */
    void delegateTask(DelegateTaskRequest request);

    /**
     * 加签 审批过程中临时增加审批人
     *
     * @param request 加签请求
     */
    void addSigners(AddSignerRequest request);

    /**
     * 自由跳转 管理员强制将流程跳转到任意节点
     *
     * @param request 跳转请求
     */
    void jumpProcess(JumpProcessRequest request);

    /**
     * 挂起流程实例 暂停流程执行
     *
     * @param processInstanceId 流程实例ID
     * @param reason 挂起原因
     */
    void suspendProcessInstance(String processInstanceId, String reason);

    /**
     * 激活流程实例 恢复流程执行
     *
     * @param processInstanceId 流程实例ID
     */
    void activateProcessInstance(String processInstanceId);

    /**
     * 会签任务 处理多人同时审批同一任务的情况
     *
     * @param request 会签任务请求对象
     */
    void cosignTask(ApproveTaskRequest request);

    /**
     * 获取流程实例详情
     *
     * @param processInstanceId 流程实例ID
     * @return 流程实例详情
     */
    WfProcessInstance getProcessInstanceDetail(String processInstanceId);

    /**
     * 获取流程变量
     *
     * @param processInstanceId 流程实例ID
     * @return 流程变量映射
     */
    Map<String, Object> getProcessVariables(String processInstanceId);

    /**
     * 设置流程变量
     *
     * @param processInstanceId 流程实例ID
     * @param variables 变量映射
     */
    void setProcessVariables(String processInstanceId, Map<String, Object> variables);

    /**
     * 转办任务
     *
     * @param taskId 任务ID
     * @param targetUserId 目标用户ID
     */
    void transferTask(String taskId, Long targetUserId);

    /**
     * 拿回任务 (Retrieve) 审批人发现误批，在下一节点未处理前将任务拿回
     *
     * @param taskId 当前任务ID (下一节点的任务)
     * @param userId 操作人ID (上一节点的审批人)
     */
    void retrieveTask(String taskId, Long userId);

    /**
     * 催办任务 发送消息催促审批人处理
     *
     * @param taskId 任务ID
     * @param urgerId 催办人ID
     */
    void urgeTask(String taskId, Long urgerId);

    /**
     * 添加抄送 将流程同步给知情人员
     *
     * @param processInstanceId 流程实例ID
     * @param userIds 抄送人ID列表
     */
    void addCc(String processInstanceId, List<Long> userIds);

    /**
     * 批量审批 一次性通过多个任务
     *
     * @param taskIds 任务ID列表
     * @param comment 审批意见
     * @param userId 审批人ID
     */
    void batchApprove(List<String> taskIds, String comment, Long userId);
}
