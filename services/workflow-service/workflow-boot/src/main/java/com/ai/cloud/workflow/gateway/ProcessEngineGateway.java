package com.ai.cloud.workflow.gateway;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.runtime.ChangeActivityStateBuilder;

import com.ai.cloud.workflow.gateway.dto.HistoricTaskDetail;
import com.ai.cloud.workflow.gateway.dto.ProcessDefinitionDetail;
import com.ai.cloud.workflow.gateway.dto.ProcessInstanceDetail;
import com.ai.cloud.workflow.gateway.dto.TaskDetail;

/**
 * 流程引擎网关接口 封装 Flowable 引擎核心操作，隔离业务服务与底层引擎依赖
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
public interface ProcessEngineGateway {

    // ==================== 流程实例操作 ====================

    /**
     * 启动流程实例
     *
     * @param processDefKey 流程定义 Key
     * @param businessKey 业务 Key
     * @param variables 流程变量
     * @return 流程实例 ID
     */
    String startProcess(String processDefKey, String businessKey, Map<String, Object> variables);

    /**
     * 删除流程实例
     *
     * @param processInstanceId 流程实例 ID
     * @param reason 删除原因
     */
    void deleteProcessInstance(String processInstanceId, String reason);

    /**
     * 挂起流程实例
     *
     * @param processInstanceId 流程实例 ID
     */
    void suspendProcessInstance(String processInstanceId);

    /**
     * 激活流程实例
     *
     * @param processInstanceId 流程实例 ID
     */
    void activateProcessInstance(String processInstanceId);

    /**
     * 查询流程实例 (运行中)
     *
     * @param processInstanceId 流程实例 ID
     * @return 流程实例详情，不存在返回 null
     */
    ProcessInstanceDetail getProcessInstance(String processInstanceId);

    /**
     * 查询流程实例 (运行中，通过查询接口)
     *
     * @param processInstanceId 流程实例 ID
     * @return 流程实例对象，不存在返回 null
     */
    org.flowable.engine.runtime.ProcessInstance getRunningProcessInstance(String processInstanceId);

    /**
     * 查询历史流程实例
     *
     * @param processInstanceId 流程实例 ID
     * @return 历史流程实例，不存在返回 null
     */
    org.flowable.engine.history.HistoricProcessInstance getHistoricProcessInstance(
            String processInstanceId);

    // ==================== 任务操作 ====================

    /**
     * 查询任务
     *
     * @param taskId 任务 ID
     * @return 任务详情，不存在返回 null
     */
    TaskDetail getTask(String taskId);

    /**
     * 查询任务 (Flowable 原生对象)
     *
     * @param taskId 任务 ID
     * @return 任务对象，不存在返回 null
     */
    org.flowable.task.api.Task getTaskEntity(String taskId);

    /**
     * 完成任务
     *
     * @param taskId 任务 ID
     * @param variables 流程变量
     */
    void completeTask(String taskId, Map<String, Object> variables);

    /**
     * 签收任务
     *
     * @param taskId 任务 ID
     * @param userId 用户 ID
     */
    void claimTask(String taskId, String userId);

    /**
     * 设置任务办理人
     *
     * @param taskId 任务 ID
     * @param userId 用户 ID
     */
    void setAssignee(String taskId, String userId);

    /**
     * 委派任务
     *
     * @param taskId 任务 ID
     * @param userId 用户 ID
     */
    void delegateTask(String taskId, String userId);

    /**
     * 添加候选用户
     *
     * @param taskId 任务 ID
     * @param userId 用户 ID
     */
    void addCandidateUser(String taskId, String userId);

    /**
     * 查询流程实例下的所有活跃任务
     *
     * @param processInstanceId 流程实例 ID
     * @return 任务列表
     */
    List<TaskDetail> getActiveTasksByProcessInstanceId(String processInstanceId);

    /**
     * 查询流程实例下的所有活跃任务 (Flowable 原生对象)
     *
     * @param processInstanceId 流程实例 ID
     * @return 任务列表
     */
    List<org.flowable.task.api.Task> getActiveTaskEntities(String processInstanceId);

    /**
     * 检查用户是否为任务候选人
     *
     * @param taskId 任务 ID
     * @param userId 用户 ID
     * @return 是否为候选人
     */
    boolean isTaskCandidateUser(String taskId, String userId);

    /**
     * 获取任务的身份链接 (候选人/组)
     *
     * @param taskId 任务 ID
     * @return 身份链接列表
     */
    List<org.flowable.identitylink.api.IdentityLink> getIdentityLinksForTask(String taskId);

    // ==================== 流程变量 ====================

    /**
     * 设置流程变量
     *
     * @param processInstanceId 流程实例 ID
     * @param variables 流程变量
     */
    void setProcessVariables(String processInstanceId, Map<String, Object> variables);

    /**
     * 设置单个流程变量
     *
     * @param processInstanceId 流程实例 ID
     * @param variableName 变量名
     * @param value 变量值
     */
    void setProcessVariable(String processInstanceId, String variableName, Object value);

    /**
     * 获取流程变量
     *
     * @param processInstanceId 流程实例 ID
     * @param variableName 变量名
     * @return 变量值
     */
    Object getProcessVariable(String processInstanceId, String variableName);

    /**
     * 获取所有流程变量
     *
     * @param processInstanceId 流程实例 ID
     * @return 变量映射
     */
    Map<String, Object> getProcessVariables(String processInstanceId);

    /**
     * 移除流程变量
     *
     * @param processInstanceId 流程实例 ID
     * @param variableName 变量名
     */
    void removeProcessVariable(String processInstanceId, String variableName);

    // ==================== 流程跳转 ====================

    /**
     * 创建活动状态变更构建器
     *
     * @param processInstanceId 流程实例 ID
     * @return 构建器
     */
    ChangeActivityStateBuilder createChangeActivityStateBuilder(String processInstanceId);

    // ==================== 历史查询 ====================

    /**
     * 查询流程实例的历史任务
     *
     * @param processInstanceId 流程实例 ID
     * @return 历史任务列表
     */
    List<HistoricTaskDetail> getHistoricTasksByProcessInstanceId(String processInstanceId);

    /**
     * 查询流程实例的历史任务 (Flowable 原生对象)
     *
     * @param processInstanceId 流程实例 ID
     * @return 历史任务列表
     */
    List<org.flowable.task.api.history.HistoricTaskInstance> getHistoricTaskEntities(
            String processInstanceId);

    // ==================== BPMN 模型 ====================

    /**
     * 获取 BPMN 模型
     *
     * @param processDefinitionId 流程定义 ID
     * @return BPMN 模型
     */
    BpmnModel getBpmnModel(String processDefinitionId);

    // ==================== 评论 ====================

    /**
     * 添加任务评论
     *
     * @param taskId 任务 ID
     * @param processInstanceId 流程实例 ID
     * @param comment 评论内容
     */
    void addComment(String taskId, String processInstanceId, String comment);

    // ==================== 多实例 ====================

    /**
     * 添加多实例执行分支 (用于加签)
     *
     * @param activityId 活动 ID
     * @param executionId 执行流 ID
     * @param variables 变量
     */
    void addMultiInstanceExecution(
            String activityId, String executionId, Map<String, Object> variables);

    // ==================== 流程定义 ====================

    /**
     * 查询最新版本的流程定义
     *
     * @param processDefKey 流程定义 Key
     * @return 流程定义，不存在返回 null
     */
    org.flowable.engine.repository.ProcessDefinition getLatestProcessDefinition(
            String processDefKey);

    /**
     * 查询流程定义列表
     *
     * @param processDefKey 流程定义 Key
     * @return 流程定义列表
     */
    List<org.flowable.engine.repository.ProcessDefinition> getProcessDefinitions(
            String processDefKey);

    /**
     * 查询所有最新版本的流程定义（返回 DTO）
     *
     * @return 流程定义详情列表
     */
    List<ProcessDefinitionDetail> getAllLatestProcessDefinitions();

    // ==================== 流程图 ====================

    /**
     * 生成流程实例高亮运行图
     *
     * @param processInstanceId 流程实例 ID
     * @return PNG 图片输入流，流程无图形信息时返回 null
     */
    InputStream generateProcessInstanceDiagram(String processInstanceId);

    // ==================== 执行流查询 ====================

    /**
     * 查询流程实例的执行流
     *
     * @param processInstanceId 流程实例 ID
     * @return 执行流列表
     */
    List<org.flowable.engine.runtime.Execution> getExecutions(String processInstanceId);
}
