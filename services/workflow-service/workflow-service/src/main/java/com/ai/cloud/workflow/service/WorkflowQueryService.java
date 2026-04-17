package com.ai.cloud.workflow.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.flowable.engine.repository.ProcessDefinition;

import com.ai.cloud.workflow.api.vo.FlowNodeRecordVO;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.TaskQueryRequest;
import com.ai.cloud.workflow.api.vo.UserProcessStatsVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;

/**
 * 工作流查询服务接口 提供各种查询场景的接口定义
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface WorkflowQueryService {

    /**
     * 根据多种条件查询流程实例
     *
     * @param processDefinitionKey 流程定义KEY
     * @param status 流程状态
     * @param initiatorId 发起人ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param businessKey 业务键
     * @param tenantId 租户ID
     * @return 流程实例列表
     */
    List<ProcessInstanceVO> queryProcessInstances(
            String processDefinitionKey,
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String businessKey,
            Long tenantId);

    /**
     * 查询用户的任务
     *
     * @param request 任务查询请求
     * @return 任务列表
     */
    List<WfProcessApprovalRecords> queryUserTasks(TaskQueryRequest request);

    /**
     * 查询流程实例的审批历史
     *
     * @param processInstanceId 流程实例ID
     * @param tenantId 租户ID
     * @return 审批记录列表
     */
    List<WfProcessApprovalRecords> queryApprovalHistory(String processInstanceId, Long tenantId);

    /**
     * 查询流程实例的当前任务
     *
     * @param processInstanceId 流程实例ID
     * @return 当前任务信息
     */
    ProcessInstanceVO getCurrentTask(String processInstanceId);

    /**
     * 获取流程统计信息
     *
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @return 流程统计信息
     */
    UserProcessStatsVO getProcessStatistics(
            Long tenantId, Long userId);

    /**
     * 查询指定用户的待办任务数量
     *
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 待办任务数量
     */
    Long countPendingTasks(Long userId, Long tenantId);

    /**
     * 查询指定用户的已办任务数量
     *
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 已办任务数量
     */
    Long countCompletedTasks(Long userId, Long tenantId);

    /**
     * 查询流程定义信息
     *
     * @param processDefinitionKey 流程定义KEY
     * @param tenantId 租户ID
     * @return 流程定义信息
     */
    ProcessDefinition getProcessDefinition(
            String processDefinitionKey, Long tenantId);

    /**
     * 获取流程变量
     *
     * @param processInstanceId 流程实例ID
     * @return 流程变量映射
     */
    Map<String, Object> getProcessVariables(String processInstanceId);

    /**
     * 获取流程执行路径
     *
     * @param processInstanceId 流程实例ID
     * @return 执行路径信息
     */
    List<String> getProcessExecutionPath(String processInstanceId);

    /**
     * 查询流程实例的活跃节点
     *
     * @param processInstanceId 流程实例ID
     * @return 活跃节点列表
     */
    List<String> getActiveNodes(String processInstanceId);

    /**
     * 获取任务表单数据 获取指定任务的表单数据（如果流程定义了表单）
     *
     * @param taskId 任务ID
     * @return 表单数据
     */
    Object getTaskFormData(String taskId);

    /**
     * 获取流程流转时间轴 (统一列表，时间倒序) 包含“已审批”和“待审批”节点，用于前端渲染时间轴。
     *
     * @param processInstanceId 流程实例ID
     * @return 流转记录列表
     */
    List<FlowNodeRecordVO> getProcessTimeline(String processInstanceId);
}
