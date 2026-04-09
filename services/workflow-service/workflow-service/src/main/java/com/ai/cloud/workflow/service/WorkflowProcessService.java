package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;

/**
 * 工作流流程服务接口 专门处理两个XML流程模型文件的启动、审批、查询等操作
 *
 * <p>两个流程定义： 1. 项目等级评定 (fwoBuildingLevel) - 复杂的审批流程，包含品管和开发多级审批 2. 合同预审 (preApproval) -
 * 合同预审流程，包含多级审批和特殊条件审批
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface WorkflowProcessService {

    /**
     * 启动项目等级评定流程
     *
     * <p>流程特点： - 首先判断是否为32城优质楼宇 - 如果是，则进入品管信息审批（多人） - 如果不是，则根据配置进入开发一级、二级、三级、四级审批 - 包含多个审批网关和条件分支
     *
     * @param request 启动流程请求对象
     * @return 流程实例ID
     */
    String startBuildingLevelEvaluation(InitiateProcessRequest request);

    /**
     * 启动合同预审流程
     *
     * <p>流程特点： - 首先判断是否为32城优质楼宇 - 非优质楼宇则根据配置进入开发多级审批 - 包含主力位判断、价格超标审批等复杂逻辑
     *
     * @param request 启动流程请求对象
     * @return 流程实例ID
     */
    String startContractPreApproval(InitiateProcessRequest request);

    /**
     * 审批项目等级评定流程任务 处理项目等级评定流程中的各类审批任务
     *
     * <p>任务类型包括： - qa_group1: 品管信息审批（多人） - dp_group1-4: 开发各级审批 - qa_group3: 品管终审（单人） - dp_group6:
     * 开发四级审批
     *
     * @param request 审批任务请求对象
     */
    void approveBuildingLevelTask(ApproveTaskRequest request);

    /**
     * 审批合同预审流程任务 处理合同预审流程中的各类审批任务
     *
     * <p>任务类型包括： - qa_group1: 品管信息审批 - dp_group1-4: 开发各级审批 - dp_group5: 开发特批 - dp_group6-9: 特殊价格审批
     *
     * @param request 审批任务请求对象
     */
    void approveContractTask(ApproveTaskRequest request);

    /**
     * 拒绝项目等级评定流程任务
     *
     * @param request 拒绝任务请求对象
     */
    void rejectBuildingLevelTask(RejectTaskRequest request);

    /**
     * 拒绝合同预审流程任务
     *
     * @param request 拒绝任务请求对象
     */
    void rejectContractTask(RejectTaskRequest request);

    /**
     * 回退项目等级评定流程
     *
     * @param request 回退流程请求对象
     */
    void rollbackBuildingLevelProcess(RollbackProcessRequest request);

    /**
     * 回退合同预审流程
     *
     * @param request 回退流程请求对象
     */
    void rollbackContractProcess(RollbackProcessRequest request);

    /**
     * 终止项目等级评定流程
     *
     * @param request 终止流程请求对象
     */
    void terminateBuildingLevelProcess(TerminateProcessRequest request);

    /**
     * 终止合同预审流程
     *
     * @param request 终止流程请求对象
     */
    void terminateContractProcess(TerminateProcessRequest request);

    /**
     * 查询项目等级评定流程实例
     *
     * @param status 流程状态
     * @param initiatorId 发起人ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param tenantId 租户ID
     * @return 流程实例列表
     */
    List<WfProcessInstancesView> getBuildingLevelInstances(
            String status,
            Long initiatorId,
            java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime,
            Long tenantId);

    /**
     * 查询合同预审流程实例
     *
     * @param status 流程状态
     * @param initiatorId 发起人ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param tenantId 租户ID
     * @return 流程实例列表
     */
    List<WfProcessInstancesView> getContractPreApprovalInstances(
            String status,
            Long initiatorId,
            java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime,
            Long tenantId);

    /**
     * 获取项目等级评定流程的审批人员 根据流程变量和业务数据动态计算审批人员
     *
     * @param processInstanceId 流程实例ID
     * @param taskId 任务ID
     * @param businessData 业务数据
     * @return 审批人员列表
     */
    List<UserInfoDTO> getBuildingLevelApprovers(
            String processInstanceId, String taskId, Map<String, Object> businessData);

    /**
     * 获取合同预审流程的审批人员 根据流程变量和业务数据动态计算审批人员
     *
     * @param processInstanceId 流程实例ID
     * @param taskId 任务ID
     * @param businessData 业务数据
     * @return 审批人员列表
     */
    List<UserInfoDTO> getContractPreApprovalApprovers(
            String processInstanceId, String taskId, Map<String, Object> businessData);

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
     * 获取流程定义信息 获取指定流程定义的基本信息
     *
     * @param processDefinitionKey 流程定义KEY
     * @return 流程定义信息
     */
    org.flowable.engine.repository.ProcessDefinition getProcessDefinition(
            String processDefinitionKey);

    /**
     * 获取流程执行路径 获取流程实例的执行路径信息
     *
     * @param processInstanceId 流程实例ID
     * @return 执行路径信息
     */
    List<String> getProcessExecutionPath(String processInstanceId);

    /**
     * 获取流程当前节点信息 获取流程实例当前正在执行的节点信息
     *
     * @param processInstanceId 流程实例ID
     * @return 当前节点信息
     */
    String getCurrentActivity(String processInstanceId);

    /**
     * 部署流程定义 从XML文件部署流程定义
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
     * 获取所有已部署的流程定义
     *
     * @return 流程定义列表
     */
    List<org.flowable.engine.repository.ProcessDefinition> getAllProcessDefinitions();

    /**
     * 导入BPMN文件并部署流程定义 支持导入.bpmn20.xml等合规的BPMN文件
     *
     * @param bpmnContent BPMN文件内容
     * @param request 导入请求参数
     * @return 部署后的流程定义ID
     */
    String importBpmnFile(
            String bpmnContent,
            com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest request);

    /**
     * 获取流程图 获取指定流程定义的流程图（PNG格式）
     *
     * @param processDefinitionId 流程定义ID
     * @return 流程图输入流
     */
    java.io.InputStream getProcessDiagram(String processDefinitionId);

    /**
     * 激活流程定义 激活指定流程定义，使其可以启动新流程
     *
     * @param processDefinitionId 流程定义ID
     */
    void activateProcessDefinition(String processDefinitionId);

    /**
     * 挂起流程定义 挂起指定流程定义，使其不能启动新流程
     *
     * @param processDefinitionId 流程定义ID
     */
    void suspendProcessDefinition(String processDefinitionId);

    /**
     * 删除流程定义 删除指定流程定义及其相关部署信息
     *
     * @param processDefinitionId 流程定义ID
     */
    void deleteProcessDefinition(String processDefinitionId);
}
