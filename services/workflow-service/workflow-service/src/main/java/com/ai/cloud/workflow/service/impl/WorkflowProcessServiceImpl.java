package com.ai.cloud.workflow.service.impl;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.api.dto.ApprovalActionContext;
import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.ProcessInstanceVO;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.dao.mapper.WfProcessInstancesViewMapper;
import com.ai.cloud.workflow.service.ApprovalRecordService;
import com.ai.cloud.workflow.service.CustomTaskAssignmentHandler;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.RbacIntegrationService;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流流程服务实现类 实现两个XML流程模型文件的启动、审批、查询等操作 两个流程定义： 1. 项目等级评定 (fwoBuildingLevel) - 复杂的审批流程，包含品管和开发多级审批
 * 2. 合同预审 (preApproval) - 合同预审流程，包含多级审批和特殊条件审批
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowProcessServiceImpl implements WorkflowProcessService {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final RepositoryService repositoryService;
    private final WfProcessInstancesViewMapper processInstanceViewMapper;
    private final ApprovalRecordService approvalRecordService;
    private final PersonalProcessQueryService personalProcessQueryService;
    private final WorkflowQueryService workflowQueryService;
    private final RbacIntegrationService rbacIntegrationService;
    private final CustomTaskAssignmentHandler customTaskAssignmentHandler;

    /**
     * 启动项目等级评定流程 流程特点： - 首先判断是否为32城优质楼宇 - 如果是，则进入品管信息审批（多人） - 如果不是，则根据配置进入开发一级、二级、三级、四级审批 -
     * 包含多个审批网关和条件分支
     *
     * @param request 启动流程请求对象
     * @return 流程实例ID
     */
    @Override
    @Transactional
    public String startBuildingLevelEvaluation(InitiateProcessRequest request) {

        log.info(
                "启动项目等级评定流程: 发起人ID={}, 业务键={}", request.getInitiatorId(), request.getBusinessKey());

        // 设置流程定义KEY
        request.setProcessDefinitionKey("fwoBuildingLevel");

        // 准备流程变量 - 项目等级评定流程特有的业务变量
        Map<String, Object> variables = prepareBuildingLevelVariables(request);
        if (request.getVariables() != null) {
            variables.putAll(request.getVariables());
        }

        // 启动流程
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceBuilder()
                        .processDefinitionKey(request.getProcessDefinitionKey())
                        .businessKey(request.getBusinessKey())
                        .variables(variables)
                        .start();

        String processInstanceId = processInstance.getId();
        log.info("项目等级评定流程启动成功: 流程实例ID={}", processInstanceId);

        // 创建流程实例视图记录
        personalProcessQueryService.createProcessInstanceView(processInstanceId, request);

        // 记录流程启动日志
        recordProcessInitiation(processInstanceId, request);

        return processInstanceId;
    }

    /**
     * 启动合同预审流程 流程特点： - 首先判断是否为32城优质楼宇 - 非优质楼宇则根据配置进入开发多级审批 - 包含主力位判断、价格超标审批等复杂逻辑
     *
     * @param request 启动流程请求对象
     * @return 流程实例ID
     */
    @Override
    @Transactional
    public String startContractPreApproval(InitiateProcessRequest request) {

        log.info("启动合同预审流程: 发起人ID={}, 业务键={}", request.getInitiatorId(), request.getBusinessKey());

        // 设置流程定义KEY
        request.setProcessDefinitionKey("preApproval");

        // 准备流程变量 - 合同预审流程特有的业务变量
        Map<String, Object> variables = prepareContractPreApprovalVariables(request);
        if (request.getVariables() != null) {
            variables.putAll(request.getVariables());
        }

        // 启动流程
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceBuilder()
                        .processDefinitionKey(request.getProcessDefinitionKey())
                        .businessKey(request.getBusinessKey())
                        .variables(variables)
                        .start();

        String processInstanceId = processInstance.getId();
        log.info("合同预审流程启动成功: 流程实例ID={}", processInstanceId);

        // 创建流程实例视图记录
        personalProcessQueryService.createProcessInstanceView(processInstanceId, request);

        // 记录流程启动日志
        recordProcessInitiation(processInstanceId, request);

        return processInstanceId;
    }

    /**
     * 审批项目等级评定流程任务 处理项目等级评定流程中的各类审批任务 任务类型包括： - qa_group1: 品管信息审批（多人） - dp_group1-4: 开发各级审批 -
     * qa_group3: 品管终审（单人） - dp_group6: 开发四级审批
     *
     * @param request 审批任务请求对象
     */
    @Override
    @Transactional
    public void approveBuildingLevelTask(ApproveTaskRequest request) {

        log.info("审批项目等级评定任务: 任务ID={}, 审批人ID={}", request.getTaskId(), request.getApproverId());

        // 验证任务是否存在且属于当前用户
        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey("fwoBuildingLevel") // 确保是项目等级评定流程
                        .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在或不属于当前用户，或不是项目等级评定流程: " + request.getTaskId());
        }

        // 准备任务变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "pass"); // 表示通过
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "APPROVE");

        // 如果是会签任务，需要特殊处理
        if (Boolean.TRUE.equals(request.getCosignature())) {
            processCosignatureTask(task, request.getApproverId(), request.getComment(), variables);
        } else {
            // 完成任务
            taskService.complete(request.getTaskId(), variables);
        }

        log.info("项目等级评定任务审批完成: 任务ID={}", request.getTaskId());

        // 记录审批操作
        recordTaskApproval(request, "APPROVE", task);
    }

    /**
     * 审批合同预审流程任务 处理合同预审流程中的各类审批任务 任务类型包括： - qa_group1: 品管信息审批 - dp_group1-4: 开发各级审批 - dp_group5:
     * 开发特批 - dp_group6-9: 特殊价格审批
     *
     * @param request 审批任务请求对象
     */
    @Override
    @Transactional
    public void approveContractTask(ApproveTaskRequest request) {

        log.info("审批合同预审流程任务: 任务ID={}, 审批人ID={}", request.getTaskId(), request.getApproverId());

        // 验证任务是否存在且属于当前用户
        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey("preApproval") // 确保是合同预审流程
                        .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在或不属于当前用户，或不是合同预审流程: " + request.getTaskId());
        }

        // 准备任务变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "pass"); // 表示通过
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "APPROVE");

        // 如果是会签任务，需要特殊处理
        if (Boolean.TRUE.equals(request.getCosignature())) {
            processCosignatureTask(task, request.getApproverId(), request.getComment(), variables);
        } else {
            // 完成任务
            taskService.complete(request.getTaskId(), variables);
        }

        log.info("合同预审任务审批完成: 任务ID={}", request.getTaskId());

        // 记录审批操作
        recordTaskApproval(request, "APPROVE", task);
    }

    /**
     * 拒绝项目等级评定流程任务
     *
     * @param request 拒绝任务请求对象
     */
    @Override
    @Transactional
    public void rejectBuildingLevelTask(RejectTaskRequest request) {

        log.info("拒绝项目等级评定任务: 任务ID={}, 拒绝人ID={}", request.getTaskId(), request.getApproverId());

        // 验证任务是否存在且属于当前用户
        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey("fwoBuildingLevel") // 确保是项目等级评定流程
                        .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在或不属于当前用户，或不是项目等级评定流程: " + request.getTaskId());
        }

        // 准备任务变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "reject"); // 表示拒绝
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "REJECT");

        // 完成任务
        taskService.complete(request.getTaskId(), variables);

        log.info("项目等级评定任务拒绝完成: 任务ID={}", request.getTaskId());

        // 记录审批操作
        recordTaskRejection(request, task);
    }

    /**
     * 拒绝合同预审流程任务
     *
     * @param request 拒绝任务请求对象
     */
    @Override
    @Transactional
    public void rejectContractTask(RejectTaskRequest request) {

        log.info("拒绝合同预审流程任务: 任务ID={}, 拒绝人ID={}", request.getTaskId(), request.getApproverId());

        // 验证任务是否存在且属于当前用户
        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey("preApproval") // 确保是合同预审流程
                        .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在或不属于当前用户，或不是合同预审流程: " + request.getTaskId());
        }

        // 准备任务变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "reject"); // 表示拒绝
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "REJECT");

        // 完成任务
        taskService.complete(request.getTaskId(), variables);

        log.info("合同预审任务拒绝完成: 任务ID={}", request.getTaskId());

        // 记录审批操作
        recordTaskRejection(request, task);
    }

    /**
     * 回退项目等级评定流程
     *
     * @param request 回退流程请求对象
     */
    @Override
    @Transactional
    public void rollbackBuildingLevelProcess(RollbackProcessRequest request) {

        log.info(
                "回退项目等级评定流程: 流程实例ID={}, 目标节点={}",
                request.getProcessInstanceId(),
                request.getTargetNodeId());

        // 检查流程实例是否属于项目等级评定流程
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .processDefinitionKey("fwoBuildingLevel")
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在或不是项目等级评定流程: " + request.getProcessInstanceId());
        }

        // 实现回退逻辑 - 这里使用流程变量标记回退状态
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_to", request.getTargetNodeId());
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_reason", request.getReason());
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_by", request.getOperatorId());
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_time", LocalDateTime.now());

        log.info("项目等级评定流程回退标记完成: 流程实例ID={}", request.getProcessInstanceId());

        // 记录回退操作
        recordRollbackAction(request, "fwoBuildingLevel");
    }

    /**
     * 回退合同预审流程
     *
     * @param request 回退流程请求对象
     */
    @Override
    @Transactional
    public void rollbackContractProcess(RollbackProcessRequest request) {

        log.info(
                "回退合同预审流程: 流程实例ID={}, 目标节点={}",
                request.getProcessInstanceId(),
                request.getTargetNodeId());

        // 检查流程实例是否属于合同预审流程
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .processDefinitionKey("preApproval")
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在或不是合同预审流程: " + request.getProcessInstanceId());
        }

        // 实现回退逻辑 - 这里使用流程变量标记回退状态
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_to", request.getTargetNodeId());
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_reason", request.getReason());
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_by", request.getOperatorId());
        runtimeService.setVariable(
                request.getProcessInstanceId(), "rollback_time", LocalDateTime.now());

        log.info("合同预审流程回退标记完成: 流程实例ID={}", request.getProcessInstanceId());

        // 记录回退操作
        recordRollbackAction(request, "preApproval");
    }

    /**
     * 终止项目等级评定流程
     *
     * @param request 终止流程请求对象
     */
    @Override
    @Transactional
    public void terminateBuildingLevelProcess(TerminateProcessRequest request) {

        log.info(
                "终止项目等级评定流程: 流程实例ID={}, 原因={}",
                request.getProcessInstanceId(),
                request.getReason());

        // 检查流程实例是否属于项目等级评定流程
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .processDefinitionKey("fwoBuildingLevel")
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在或不是项目等级评定流程: " + request.getProcessInstanceId());
        }

        // 删除流程实例
        runtimeService.deleteProcessInstance(request.getProcessInstanceId(), request.getReason());

        log.info("项目等级评定流程终止完成: 流程实例ID={}", request.getProcessInstanceId());

        // 记录终止操作
        recordTerminationAction(request, "fwoBuildingLevel");
    }

    /**
     * 终止合同预审流程
     *
     * @param request 终止流程请求对象
     */
    @Override
    @Transactional
    public void terminateContractProcess(TerminateProcessRequest request) {

        log.info("终止合同预审流程: 流程实例ID={}, 原因={}", request.getProcessInstanceId(), request.getReason());

        // 检查流程实例是否属于合同预审流程
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .processDefinitionKey("preApproval")
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在或不是合同预审流程: " + request.getProcessInstanceId());
        }

        // 删除流程实例
        runtimeService.deleteProcessInstance(request.getProcessInstanceId(), request.getReason());

        log.info("合同预审流程终止完成: 流程实例ID={}", request.getProcessInstanceId());

        // 记录终止操作
        recordTerminationAction(request, "preApproval");
    }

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
    @Override
    public List<WfProcessInstancesView> getBuildingLevelInstances(
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Long tenantId) {

        log.debug(
                "查询项目等级评定流程实例: 状态={}, 发起人={}, 时间范围=[{},{}], 租户={}",
                status,
                initiatorId,
                startTime,
                endTime,
                tenantId);

        return workflowQueryService
                .queryProcessInstances(
                        "fwoBuildingLevel", status, initiatorId, startTime, endTime, null, tenantId)
                .stream()
                .map(vo -> convertToEntity(vo))
                .collect(Collectors.toList());
    }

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
    @Override
    public List<WfProcessInstancesView> getContractPreApprovalInstances(
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Long tenantId) {

        log.debug(
                "查询合同预审流程实例: 状态={}, 发起人={}, 时间范围=[{},{}], 租户={}",
                status,
                initiatorId,
                startTime,
                endTime,
                tenantId);

        return workflowQueryService
                .queryProcessInstances(
                        "preApproval", status, initiatorId, startTime, endTime, null, tenantId)
                .stream()
                .map(vo -> convertToEntity(vo))
                .collect(Collectors.toList());
    }

    /**
     * 获取项目等级评定流程的审批人员 根据流程变量和业务数据动态计算审批人员
     *
     * @param processInstanceId 流程实例ID
     * @param taskId 任务ID
     * @param businessData 业务数据
     * @return 审批人员列表
     */
    @Override
    public List<UserInfoDTO> getBuildingLevelApprovers(
            String processInstanceId, String taskId, Map<String, Object> businessData) {

        log.debug("获取项目等级评定流程审批人员: 流程实例={}, 任务={}", processInstanceId, taskId);

        // 获取任务信息以确定节点ID
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();

        if (task != null) {
            // 根据任务定义KEY获取审批人员配置
            String nodeId = task.getTaskDefinitionKey();
            return rbacIntegrationService.getCandidateApprovers(
                    "fwoBuildingLevel", nodeId, businessData);
        }

        return new ArrayList<>();
    }

    /**
     * 获取合同预审流程的审批人员 根据流程变量和业务数据动态计算审批人员
     *
     * @param processInstanceId 流程实例ID
     * @param taskId 任务ID
     * @param businessData 业务数据
     * @return 审批人员列表
     */
    @Override
    public List<UserInfoDTO> getContractPreApprovalApprovers(
            String processInstanceId, String taskId, Map<String, Object> businessData) {

        log.debug("获取合同预审流程审批人员: 流程实例={}, 任务={}", processInstanceId, taskId);

        // 获取任务信息以确定节点ID
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();

        if (task != null) {
            // 根据任务定义KEY获取审批人员配置
            String nodeId = task.getTaskDefinitionKey();
            return rbacIntegrationService.getCandidateApprovers(
                    "preApproval", nodeId, businessData);
        }

        return new ArrayList<>();
    }

    /**
     * 获取流程变量 获取指定流程实例的变量信息
     *
     * @param processInstanceId 流程实例ID
     * @return 流程变量映射
     */
    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {

        return runtimeService.getVariables(processInstanceId);
    }

    /**
     * 设置流程变量 为指定流程实例设置变量
     *
     * @param processInstanceId 流程实例ID
     * @param variables 变量映射
     */
    @Override
    public void setProcessVariables(String processInstanceId, Map<String, Object> variables) {

        runtimeService.setVariables(processInstanceId, variables);
    }

    /**
     * 获取流程定义信息 获取指定流程定义的基本信息
     *
     * @param processDefinitionKey 流程定义KEY
     * @return 流程定义信息
     */
    @Override
    public ProcessDefinition getProcessDefinition(String processDefinitionKey) {

        List<ProcessDefinition> definitions =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .latestVersion()
                        .list();

        if (!definitions.isEmpty()) {
            return definitions.get(0);
        }

        return null;
    }

    /**
     * 获取流程执行路径 获取流程实例的执行路径信息
     *
     * @param processInstanceId 流程实例ID
     * @return 执行路径信息
     */
    @Override
    public List<String> getProcessExecutionPath(String processInstanceId) {
        // 获取当前活动节点
        List<org.flowable.engine.runtime.Execution> executions =
                runtimeService
                        .createExecutionQuery()
                        .processInstanceId(processInstanceId)
                        .onlyChildExecutions()
                        .list();

        return executions.stream()
                .filter(execution -> execution.getActivityId() != null)
                .map(org.flowable.engine.runtime.Execution::getActivityId)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取流程当前节点信息 获取流程实例当前正在执行的节点信息
     *
     * @param processInstanceId 流程实例ID
     * @return 当前节点信息
     */
    @Override
    public String getCurrentActivity(String processInstanceId) {

        List<org.flowable.engine.runtime.Execution> executions =
                runtimeService
                        .createExecutionQuery()
                        .processInstanceId(processInstanceId)
                        .onlyChildExecutions()
                        .list();

        if (!executions.isEmpty()) {
            return executions.get(0).getActivityId();
        }

        return null;
    }

    /**
     * 部署流程定义 从XML文件部署流程定义
     *
     * @param processDefinitionKey 流程定义KEY
     */
    @Override
    public void deployProcessDefinition(String processDefinitionKey) {

        try {
            String resourcePath = "processes/";
            String fileName = "";

            switch (processDefinitionKey) {
                case "fwoBuildingLevel":
                    fileName = "项目等级评定.bpmn20.xml";
                    break;
                case "preApproval":
                    fileName = "合同预审.bpmn20.xml";
                    break;
                default:
                    throw new IllegalArgumentException("未知的流程定义KEY: " + processDefinitionKey);
            }

            ClassPathResource resource = new ClassPathResource(resourcePath + fileName);
            if (!resource.exists()) {
                throw new RuntimeException("流程定义文件不存在: " + resourcePath + fileName);
            }

            Deployment deployment =
                    repositoryService
                            .createDeployment()
                            .addClasspathResource(resourcePath + fileName)
                            .name(processDefinitionKey + "流程定义")
                            .deploy();

            log.info("流程定义部署成功: KEY={}, 部署ID={}", processDefinitionKey, deployment.getId());
        } catch (Exception e) {
            log.error("部署流程定义失败: KEY={}, 错误={}", processDefinitionKey, e.getMessage(), e);
            throw new RuntimeException("部署流程定义失败: " + e.getMessage(), e);
        }
    }

    /**
     * 检查流程定义是否已部署
     *
     * @param processDefinitionKey 流程定义KEY
     * @return 是否已部署
     */
    @Override
    public boolean isProcessDefinitionDeployed(String processDefinitionKey) {

        long count =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .active()
                        .count();

        return count > 0;
    }

    /**
     * 获取所有已部署的流程定义
     *
     * @return 流程定义列表
     */
    @Override
    public List<ProcessDefinition> getAllProcessDefinitions() {

        return repositoryService
                .createProcessDefinitionQuery()
                .latestVersion()
                .orderByProcessDefinitionName()
                .asc()
                .list();
    }

    /**
     * 准备项目等级评定流程的变量
     *
     * @param request 启动请求
     * @return 流程变量
     */
    private Map<String, Object> prepareBuildingLevelVariables(InitiateProcessRequest request) {

        Map<String, Object> variables = new HashMap<>();
        variables.put("initiatorId", request.getInitiatorId());
        variables.put("initiatorName", request.getInitiatorName());
        variables.put("businessKey", request.getBusinessKey());
        variables.put("priority", request.getPriority());

        // 项目等级评定流程特有的变量
        // 根据业务数据设置相关变量
        if (request.getBusinessData() instanceof Map) {
            Map<String, Object> businessData = (Map<String, Object>) request.getBusinessData();

            // 设置是否为32城优质楼宇
            variables.put("isTopBuilding", businessData.getOrDefault("isTopBuilding", 0));
            // 设置是否终审
            variables.put("isFinal", businessData.getOrDefault("isFinal", 0));
            // 设置各级审批组配置
            variables.put("group1", businessData.getOrDefault("group1", ""));
            variables.put("group2", businessData.getOrDefault("group2", ""));
            variables.put("group3", businessData.getOrDefault("group3", ""));
            variables.put("group6", businessData.getOrDefault("group6", ""));
        }

        return variables;
    }

    /**
     * 准备合同预审流程的变量
     *
     * @param request 启动请求
     * @return 流程变量
     */
    private Map<String, Object> prepareContractPreApprovalVariables(
            InitiateProcessRequest request) {

        Map<String, Object> variables = new HashMap<>();
        variables.put("initiatorId", request.getInitiatorId());
        variables.put("initiatorName", request.getInitiatorName());
        variables.put("businessKey", request.getBusinessKey());
        variables.put("priority", request.getPriority());

        // 合同预审流程特有的变量
        if (request.getBusinessData() instanceof Map) {
            Map<String, Object> businessData = (Map<String, Object>) request.getBusinessData();

            // 设置是否为32城优质楼宇
            variables.put("isTopBuilding", businessData.getOrDefault("isTopBuilding", 0));
            // 设置是否终审
            variables.put("isFinal", businessData.getOrDefault("isFinal", 0));
            // 设置主力位相关变量
            variables.put("mainPosition", businessData.getOrDefault("mainPosition", 0));
            variables.put(
                    "mainBasePricePercent", businessData.getOrDefault("mainBasePricePercent", 0));
            variables.put("basePricePercent", businessData.getOrDefault("basePricePercent", 0));
            // 设置审批组配置
            variables.put("group1", businessData.getOrDefault("group1", ""));
            variables.put("group2", businessData.getOrDefault("group2", ""));
            variables.put("group3", businessData.getOrDefault("group3", ""));
            variables.put("group6", businessData.getOrDefault("group6", ""));
            // 设置特殊审批标志
            variables.put("isNeedSpecial", businessData.getOrDefault("isNeedSpecial", 0));
            variables.put("isSpecial", businessData.getOrDefault("isSpecial", 0));
            variables.put(
                    "isNeedBasePriceFiftyPercent",
                    businessData.getOrDefault("isNeedBasePriceFiftyPercent", 0));
            variables.put(
                    "isNeedBasePriceHundredPercent",
                    businessData.getOrDefault("isNeedBasePriceHundredPercent", 0));
            variables.put(
                    "isNeedBasePriceHundredPercent2",
                    businessData.getOrDefault("isNeedBasePriceHundredPercent2", 0));
        }

        return variables;
    }

    /**
     * 处理会签任务
     *
     * @param task 任务
     * @param approverId 审批人ID
     * @param comment 审批意见
     * @param variables 流程变量
     */
    private void processCosignatureTask(
            Task task, Long approverId, String comment, Map<String, Object> variables) {
        // 获取当前会签信息
        String cosignatureApprovals =
                (String) runtimeService.getVariable(task.getExecutionId(), "cosignature_approvals");
        if (cosignatureApprovals == null) {
            cosignatureApprovals = "";
        }

        // 添加当前审批人到会签列表
        cosignatureApprovals += approverId + ",";
        runtimeService.setVariable(
                task.getExecutionId(), "cosignature_approvals", cosignatureApprovals);

        // 更新会签计数
        Integer cosignatureCount =
                (Integer) runtimeService.getVariable(task.getExecutionId(), "cosignature_count");
        if (cosignatureCount == null) {
            cosignatureCount = 1;
        } else {
            cosignatureCount++;
        }
        runtimeService.setVariable(task.getExecutionId(), "cosignature_count", cosignatureCount);

        // 检查是否达到会签要求
        Integer requiredSignatures =
                (Integer) runtimeService.getVariable(task.getExecutionId(), "required_signatures");
        if (requiredSignatures == null) {
            requiredSignatures = 1; // 默认需要1个人同意
        }

        log.info("会签进度: 当前{}/总共{}", cosignatureCount, requiredSignatures);

        // 如果达到会签要求，则完成任务
        if (cosignatureCount >= requiredSignatures) {
            variables.put("cosignature_complete", true);
            taskService.complete(task.getId(), variables);
            log.info("会签任务完成: 任务ID={}, 总共{}个审批人", task.getId(), cosignatureCount);
        } else {
            log.info(
                    "会签任务待续: 任务ID={}, 还需要{}个审批人",
                    task.getId(),
                    requiredSignatures - cosignatureCount);
        }
    }

    /**
     * 记录流程启动日志
     *
     * @param processInstanceId 流程实例ID
     * @param request 启动请求
     */
    private void recordProcessInitiation(String processInstanceId, InitiateProcessRequest request) {

        ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(processInstanceId)
                        .taskId(null)
                        .nodeId(null)
                        .nodeName("流程启动")
                        .initiatorId(request.getInitiatorId())
                        .initiatorName(request.getInitiatorName())
                        .approverId(request.getInitiatorId())
                        .approverName(request.getInitiatorName())
                        .approvalAction("INITIATE")
                        .approvalComment("流程启动")
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus(null)
                        .currentTaskStatus("RUNNING")
                        .tenantId(request.getTenantId())
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录任务审批操作
     *
     * @param request 审批请求
     * @param action 审批动作
     * @param task 任务
     */
    private void recordTaskApproval(ApproveTaskRequest request, String action, Task task) {

        com.ai.cloud.workflow.api.dto.ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(task.getProcessInstanceId())
                        .executionId(task.getExecutionId())
                        .taskId(request.getTaskId())
                        .nodeId(task.getTaskDefinitionKey())
                        .nodeName(task.getName())
                        .initiatorId(request.getInitiatorId())
                        .initiatorName(request.getInitiatorName())
                        .approverId(request.getApproverId())
                        .approverName(request.getApproverName())
                        .approvalAction(action)
                        .approvalComment(request.getComment())
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("ASSIGNED")
                        .currentTaskStatus("COMPLETED")
                        .tenantId(request.getTenantId())
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录任务拒绝操作
     *
     * @param request 拒绝请求
     * @param task 任务
     */
    private void recordTaskRejection(RejectTaskRequest request, Task task) {

        com.ai.cloud.workflow.api.dto.ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(task.getProcessInstanceId())
                        .executionId(task.getExecutionId())
                        .taskId(request.getTaskId())
                        .nodeId(task.getTaskDefinitionKey())
                        .nodeName(task.getName())
                        .initiatorId(request.getInitiatorId())
                        .initiatorName(request.getInitiatorName())
                        .approverId(request.getApproverId())
                        .approverName(request.getApproverName())
                        .approvalAction("REJECT")
                        .approvalComment(request.getComment())
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("ASSIGNED")
                        .currentTaskStatus("REJECTED")
                        .tenantId(request.getTenantId())
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录回退操作
     *
     * @param request 回退请求
     * @param processDefinitionKey 流程定义KEY
     */
    private void recordRollbackAction(RollbackProcessRequest request, String processDefinitionKey) {

        com.ai.cloud.workflow.api.dto.ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(request.getProcessInstanceId())
                        .taskId(null)
                        .nodeId(request.getTargetNodeId())
                        .nodeName("流程回退")
                        .initiatorId(request.getOperatorId())
                        .initiatorName(request.getOperatorName())
                        .approverId(request.getOperatorId())
                        .approverName(request.getOperatorName())
                        .approvalAction("ROLLBACK")
                        .approvalComment(
                                "回退到节点: "
                                        + request.getTargetNodeId()
                                        + ", 原因: "
                                        + request.getReason())
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("RUNNING")
                        .currentTaskStatus("ROLLED_BACK")
                        .tenantId(request.getTenantId())
                        .businessDataSnapshot(null)
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 记录终止操作
     *
     * @param request 终止请求
     * @param processDefinitionKey 流程定义KEY
     */
    private void recordTerminationAction(
            TerminateProcessRequest request, String processDefinitionKey) {

        com.ai.cloud.workflow.api.dto.ApprovalActionContext context =
                ApprovalActionContext.builder()
                        .processInstanceId(request.getProcessInstanceId())
                        .taskId(null)
                        .nodeId(null)
                        .nodeName("流程终止")
                        .initiatorId(request.getOperatorId())
                        .initiatorName(request.getOperatorName())
                        .approverId(request.getOperatorId())
                        .approverName(request.getOperatorName())
                        .approvalAction("TERMINATE")
                        .approvalComment("流程终止, 原因: " + request.getReason())
                        .approvalTime(LocalDateTime.now())
                        .previousTaskStatus("RUNNING")
                        .currentTaskStatus("TERMINATED")
                        .tenantId(request.getTenantId())
                        .businessDataSnapshot(null)
                        .build();

        approvalRecordService.recordApprovalAction(context);
    }

    /**
     * 将VO转换为实体
     *
     * @param vo 流程实例VO
     * @return 流程实例实体
     */
    private WfProcessInstancesView convertToEntity(ProcessInstanceVO vo) {

        WfProcessInstancesView entity = new WfProcessInstancesView();
        entity.setProcessInstanceId(vo.getProcessInstanceId());
        entity.setProcessDefinitionKey(vo.getProcessDefinitionKey());
        entity.setProcessDefinitionName(vo.getProcessDefinitionName());
        entity.setInitiatorId(vo.getInitiatorId());
        entity.setInitiatorName(vo.getInitiatorName());
        entity.setBusinessKey(vo.getBusinessKey());
        entity.setBusinessDataSummary(vo.getBusinessDataSummary());
        entity.setCurrentTaskId(vo.getCurrentTaskId());
        entity.setCurrentTaskName(vo.getCurrentTaskName());
        entity.setCurrentAssigneeIds(vo.getCurrentAssigneeIds());
        entity.setCurrentAssigneeNames(vo.getCurrentAssigneeNames());
        entity.setStatus(vo.getStatus());
        entity.setStartTime(vo.getStartTime());
        entity.setEndTime(vo.getEndTime());
        entity.setDurationSeconds(vo.getDurationSeconds());
        entity.setPriority(vo.getPriority());
        entity.setProgressPercentage(vo.getProgressPercentage());
        return entity;
    }

    /**
     * 导入BPMN文件并部署流程定义
     *
     * @param bpmnContent BPMN文件内容
     * @param request 导入请求参数
     * @return 部署后的流程定义ID
     */
    @Override
    public String importBpmnFile(String bpmnContent, ImportProcessDefinitionRequest request) {

        log.info("导入BPMN文件: 流程定义KEY={}", request.getProcessDefinitionKey());

        try {
            Deployment deployment =
                    repositoryService
                            .createDeployment()
                            .name(
                                    request.getProcessDefinitionName() != null
                                            ? request.getProcessDefinitionName()
                                            : request.getProcessDefinitionKey())
                            .addString(
                                    request.getProcessDefinitionKey() + ".bpmn20.xml", bpmnContent)
                            .tenantId(
                                    request.getTenantId() != null
                                            ? String.valueOf(request.getTenantId())
                                            : "default")
                            .deploy();

            log.info(
                    "BPMN文件导入成功: 部署ID={}, 流程定义KEY={}",
                    deployment.getId(),
                    request.getProcessDefinitionKey());

            ProcessDefinition processDefinition =
                    repositoryService
                            .createProcessDefinitionQuery()
                            .deploymentId(deployment.getId())
                            .singleResult();

            return processDefinition.getId();
        } catch (Exception e) {
            log.error(
                    "BPMN文件导入失败: 流程定义KEY={}, 错误={}",
                    request.getProcessDefinitionKey(),
                    e.getMessage(),
                    e);
            throw new RuntimeException("BPMN文件导入失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取流程图 获取指定流程定义的流程图（PNG格式）
     *
     * @param processDefinitionId 流程定义ID
     * @return 流程图输入流
     */
    @Override
    public InputStream getProcessDiagram(String processDefinitionId) {
        log.info("获取流程图: 流程定义ID={}", processDefinitionId);

        ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(processDefinitionId)
                        .singleResult();

        if (processDefinition == null) {
            throw new RuntimeException("流程定义不存在: " + processDefinitionId);
        }

        // 检查是否已生成流程图
        List<String> resourceNames =
                repositoryService.getDeploymentResourceNames(processDefinition.getDeploymentId());

        String diagramResourceName = null;
        for (String name : resourceNames) {
            if (name.endsWith(".png") || name.endsWith(".jpg")) {
                diagramResourceName = name;
                break;
            }
        }

        if (diagramResourceName == null) {
            // 如果没有生成流程图，尝试自动生成
            return repositoryService.getProcessDiagram(processDefinitionId);
        }

        return repositoryService.getResourceAsStream(
                processDefinition.getDeploymentId(), diagramResourceName);
    }

    /**
     * 激活流程定义 激活指定流程定义，使其可以启动新流程
     *
     * @param processDefinitionId 流程定义ID
     */
    @Override
    @Transactional
    public void activateProcessDefinition(String processDefinitionId) {
        log.info("激活流程定义: {}", processDefinitionId);

        repositoryService.activateProcessDefinitionById(processDefinitionId, true, null);

        log.info("流程定义激活成功: {}", processDefinitionId);
    }

    /**
     * 挂起流程定义 挂起指定流程定义，使其不能启动新流程
     *
     * @param processDefinitionId 流程定义ID
     */
    @Override
    @Transactional
    public void suspendProcessDefinition(String processDefinitionId) {
        log.info("挂起流程定义: {}", processDefinitionId);

        repositoryService.suspendProcessDefinitionById(processDefinitionId, true, null);

        log.info("流程定义挂起成功: {}", processDefinitionId);
    }

    /**
     * 删除流程定义 删除指定流程定义及其相关部署信息
     *
     * @param processDefinitionId 流程定义ID
     */
    @Override
    @Transactional
    public void deleteProcessDefinition(String processDefinitionId) {
        log.info("删除流程定义: {}", processDefinitionId);

        ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(processDefinitionId)
                        .singleResult();

        if (processDefinition == null) {
            throw new RuntimeException("流程定义不存在: " + processDefinitionId);
        }

        // 检查是否有运行中的流程实例
        long runningCount =
                runtimeService
                        .createProcessInstanceQuery()
                        .processDefinitionId(processDefinitionId)
                        .count();

        if (runningCount > 0) {
            throw new RuntimeException("存在运行中的流程实例，无法删除流程定义: " + processDefinitionId);
        }

        // 删除部署（级联删除流程定义）
        repositoryService.deleteDeployment(processDefinition.getDeploymentId(), true);

        log.info("流程定义删除成功: {}", processDefinitionId);
    }
}
