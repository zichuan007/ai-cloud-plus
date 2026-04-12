package com.ai.cloud.workflow.service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.flowable.engine.repository.ProcessDefinition;

import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;

/**
 * 工作流流程服务接口 提供统一的流程启动、审批、回退、终止等操作
 * 通过 processDefinitionKey 区分不同流程类型，支持动态扩展
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02
 */
public interface WorkflowProcessService {

    /**
     * 统一启动流程入口
     *
     * @param processDefinitionKey 流程定义KEY
     * @param request              启动请求
     * @return 流程实例ID
     */
    String startProcess(String processDefinitionKey, InitiateProcessRequest request);

    /**
     * 统一审批任务入口
     *
     * @param processDefinitionKey 流程定义KEY
     * @param request              审批请求
     */
    void approveTask(String processDefinitionKey, ApproveTaskRequest request);

    /**
     * 统一拒绝任务入口
     *
     * @param processDefinitionKey 流程定义KEY
     * @param request              拒绝请求
     */
    void rejectTask(String processDefinitionKey, RejectTaskRequest request);

    /**
     * 统一回退流程入口
     *
     * @param processDefinitionKey 流程定义KEY
     * @param request              回退请求
     */
    void rollbackProcess(String processDefinitionKey, RollbackProcessRequest request);

    /**
     * 统一终止流程入口
     *
     * @param processDefinitionKey 流程定义KEY
     * @param request              终止请求
     */
    void terminateProcess(String processDefinitionKey, TerminateProcessRequest request);

    /**
     * 查询流程实例列表
     *
     * @param processDefinitionKey 流程定义KEY
     * @param status               状态
     * @param initiatorId          发起人ID
     * @param startTime            开始时间
     * @param endTime              结束时间
     * @param tenantId             租户ID
     * @return 流程实例列表
     */
    List<WfProcessInstancesView> getProcessInstances(String processDefinitionKey, String status,
                                                     Long initiatorId, LocalDateTime startTime, LocalDateTime endTime,
                                                     Long tenantId);

    /**
     * 查询审批人员列表
     *
     * @param processDefinitionKey 流程定义KEY
     * @param taskId               任务ID
     * @param businessData         业务数据
     * @return 审批人员列表
     */
    List<UserInfoDTO> getApprovers(String processDefinitionKey, String taskId,
                                   Map<String, Object> businessData);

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
     * @param variables         流程变量
     */
    void setProcessVariables(String processInstanceId, Map<String, Object> variables);

    /**
     * 获取流程定义
     *
     * @param processDefinitionKey 流程定义KEY
     * @return 流程定义
     */
    ProcessDefinition getProcessDefinition(String processDefinitionKey);

    /**
     * 获取流程执行路径
     *
     * @param processInstanceId 流程实例ID
     * @return 执行路径
     */
    List<String> getProcessExecutionPath(String processInstanceId);

    /**
     * 获取当前活动节点
     *
     * @param processInstanceId 流程实例ID
     * @return 当前活动节点ID
     */
    String getCurrentActivity(String processInstanceId);

    /**
     * 部署流程定义
     *
     * @param processDefinitionKey 流程定义KEY
     */
    void deployProcessDefinition(String processDefinitionKey);

    /**
     * 检查流程定义是否已部署
     *
     * @param processDefinitionKey 流程定义KEY
     * @return 是否已部署
     */
    boolean isProcessDefinitionDeployed(String processDefinitionKey);

    /**
     * 获取所有流程定义
     *
     * @return 流程定义列表
     */
    List<ProcessDefinition> getAllProcessDefinitions();

    /**
     * 导入BPMN文件
     *
     * @param bpmnContent BPMN内容
     * @param request     导入请求
     * @return 流程定义ID
     */
    String importBpmnFile(String bpmnContent, ImportProcessDefinitionRequest request);

    /**
     * 获取流程图
     *
     * @param processDefinitionId 流程定义ID
     * @return 流程图输入流
     */
    InputStream getProcessDiagram(String processDefinitionId);

    /**
     * 激活流程定义
     *
     * @param processDefinitionId 流程定义ID
     */
    void activateProcessDefinition(String processDefinitionId);

    /**
     * 挂起流程定义
     *
     * @param processDefinitionId 流程定义ID
     */
    void suspendProcessDefinition(String processDefinitionId);

    /**
     * 删除流程定义
     *
     * @param processDefinitionId 流程定义ID
     */
    void deleteProcessDefinition(String processDefinitionId);

}
