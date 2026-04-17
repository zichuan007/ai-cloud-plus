package com.ai.cloud.workflow.service.impl;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.image.ProcessDiagramGenerator;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.api.vo.ApproveTaskRequest;
import com.ai.cloud.workflow.api.vo.ImportProcessDefinitionRequest;
import com.ai.cloud.workflow.api.vo.InitiateProcessRequest;
import com.ai.cloud.workflow.api.vo.RejectTaskRequest;
import com.ai.cloud.workflow.api.vo.RollbackProcessRequest;
import com.ai.cloud.workflow.api.vo.TerminateProcessRequest;
import com.ai.cloud.workflow.converter.WorkflowConverter;
import com.ai.cloud.workflow.dao.entity.WfProcessInstancesView;
import com.ai.cloud.workflow.service.PersonalProcessQueryService;
import com.ai.cloud.workflow.service.ProcessModelService;
import com.ai.cloud.workflow.service.WorkflowProcessService;
import com.ai.cloud.workflow.service.WorkflowQueryService;
import com.ai.cloud.workflow.util.CosignatureHandler;
import com.ai.cloud.workflow.util.CosignatureHandler.CosignatureResult;
import com.ai.cloud.workflow.util.WorkflowActionRecorder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 工作流流程服务实现类 纯粹的流程执行器，不关心具体业务变量，只负责启动、审批、流转。 所有业务数据均由调用方（Controller）透传。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowProcessServiceImpl implements WorkflowProcessService {
    private static final Logger log = LoggerFactory.getLogger(WorkflowProcessServiceImpl.class);

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final RepositoryService repositoryService;
    private final HistoryService historyService;
    private final ProcessEngine processEngine;
    private final ProcessModelService processModelService;
    private final PersonalProcessQueryService personalProcessQueryService;
    private final WorkflowQueryService workflowQueryService;
    private final WorkflowConverter workflowConverter;

    // 共享工具组件
    private final CosignatureHandler cosignatureHandler;
    private final WorkflowActionRecorder actionRecorder;

    // ==================== 统一入口 ====================

    @Override
    @Transactional
    public String startProcess(String processDefinitionKey, InitiateProcessRequest request) {
        // 1. 校验流程定义是否存在
        ProcessDefinition definition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .latestVersion()
                        .singleResult();

        if (definition == null) {
            throw new RuntimeException("流程定义不存在: " + processDefinitionKey);
        }

        // 2. 构建流程变量
        Map<String, Object> variables = new HashMap<>();

        // 2.1 注入系统级通用变量
        variables.put("initiatorId", request.getInitiatorId());
        variables.put("initiatorName", request.getInitiatorName());
        variables.put("businessKey", request.getBusinessKey());
        variables.put("startTime", LocalDateTime.now());

        // 2.2 透传业务变量（由前端/Controller 传入的表单数据）
        if (request.getVariables() != null) {
            variables.putAll(request.getVariables());
        }
        // 兼容 businessData 字段
        if (request.getBusinessData() instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> bizVars = (Map<String, Object>) request.getBusinessData();
            variables.putAll(bizVars);
        }

        log.info(
                "启动流程: Key={}, 发起人={}, 业务变量数={}",
                processDefinitionKey,
                request.getInitiatorName(),
                variables.size());

        // 3. 启动流程实例
        org.flowable.engine.runtime.ProcessInstance instance =
                runtimeService.startProcessInstanceByKey(
                        processDefinitionKey, request.getBusinessKey(), variables);

        String processInstanceId = instance.getId();
        log.info("流程启动成功: 实例 ID={}", processInstanceId);

        // 4. 记录视图和日志
        personalProcessQueryService.createProcessInstanceView(processInstanceId, request);
        actionRecorder.recordProcessInitiation(processInstanceId, request);

        return processInstanceId;
    }

    @Override
    @Transactional
    public void approveTask(String processDefinitionKey, ApproveTaskRequest request) {

        doApproveTask(request, processDefinitionKey);
    }

    @Override
    @Transactional
    public void rejectTask(String processDefinitionKey, RejectTaskRequest request) {

        doRejectTask(request, processDefinitionKey);
    }

    @Override
    @Transactional
    public void rollbackProcess(String processDefinitionKey, RollbackProcessRequest request) {

        doRollbackProcess(request, processDefinitionKey);
    }

    @Override
    @Transactional
    public void terminateProcess(String processDefinitionKey, TerminateProcessRequest request) {

        doTerminateProcess(request, processDefinitionKey);
    }

    // ==================== 查询方法 ====================

    @Override
    public List<WfProcessInstancesView> getProcessInstances(
            String processDefinitionKey,
            String status,
            Long initiatorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Long tenantId) {

        log.debug(
                "查询流程实例: 流程定义={}, 状态={}, 发起人={}, 时间范围=[{},{}], 租户={}",
                processDefinitionKey,
                status,
                initiatorId,
                startTime,
                endTime,
                tenantId);

        return workflowQueryService
                .queryProcessInstances(
                        processDefinitionKey,
                        status,
                        initiatorId,
                        startTime,
                        endTime,
                        null,
                        tenantId)
                .stream()
                .map(workflowConverter::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {

        return runtimeService.getVariables(processInstanceId);
    }

    @Override
    public void setProcessVariables(String processInstanceId, Map<String, Object> variables) {

        runtimeService.setVariables(processInstanceId, variables);
    }

    @Override
    public ProcessDefinition getProcessDefinition(String processDefinitionKey) {

        List<ProcessDefinition> definitions =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .latestVersion()
                        .list();

        return definitions.isEmpty() ? null : definitions.get(0);
    }

    @Override
    public List<String> getProcessExecutionPath(String processInstanceId) {

        return runtimeService
                .createExecutionQuery()
                .processInstanceId(processInstanceId)
                .onlyChildExecutions()
                .list()
                .stream()
                .filter(execution -> execution.getActivityId() != null)
                .map(org.flowable.engine.runtime.Execution::getActivityId)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public String getCurrentActivity(String processInstanceId) {

        List<org.flowable.engine.runtime.Execution> executions =
                runtimeService
                        .createExecutionQuery()
                        .processInstanceId(processInstanceId)
                        .onlyChildExecutions()
                        .list();

        return executions.isEmpty() ? null : executions.get(0).getActivityId();
    }

    @Override
    public void deployProcessDefinition(String processDefinitionKey) {
        // 默认约定：BPMN 文件名必须与 processDefinitionKey 一致，且位于 classpath:processes/ 下
        // 例如 key 为 'leave'，则文件名为 'processes/leave.bpmn20.xml'
        String resourcePath = "processes/" + processDefinitionKey + ".bpmn20.xml";

        try {
            Deployment deployment =
                    repositoryService
                            .createDeployment()
                            .addClasspathResource(resourcePath)
                            .name(processDefinitionKey + "流程定义")
                            .deploy();

            log.info("流程定义部署成功: KEY={}, 部署ID={}", processDefinitionKey, deployment.getId());
        } catch (Exception e) {
            log.error("部署流程定义失败: KEY={}, 错误={}", processDefinitionKey, e.getMessage(), e);
            throw new RuntimeException("部署流程定义失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isProcessDefinitionDeployed(String processDefinitionKey) {

        return repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionKey(processDefinitionKey)
                        .active()
                        .count()
                > 0;
    }

    @Override
    public List<ProcessDefinition> getAllProcessDefinitions() {

        return repositoryService
                .createProcessDefinitionQuery()
                .latestVersion()
                .orderByProcessDefinitionName()
                .asc()
                .list();
    }

    @Override
    public String importBpmnFile(String bpmnContent, ImportProcessDefinitionRequest request) {
        // 从BPMN文件中解析流程定义信息
        String processDefKey = extractProcessDefinitionKey(bpmnContent);
        String processDefName = extractProcessDefinitionName(bpmnContent);
        String category = extractCategory(bpmnContent);

        log.info(
                "从BPMN文件解析到: key={}, name={}, category={}",
                processDefKey,
                processDefName,
                category);

        try {
            // 使用解析到的信息或默认值
            final String defKey = processDefKey != null ? processDefKey : "process";
            final String defName = processDefName != null ? processDefName : defKey;
            final String tenantIdStr =
                    request.getTenantId() != null ? String.valueOf(request.getTenantId()) : "1";

            // 1. 创建模型 (使用 ProcessModelService)
            String modelId =
                    processModelService.createModel(
                            defName, defKey, category, request.getDescription());
            log.info("创建模型成功: modelId={}, name={}", modelId, defName);

            // 2. 保存模型 XML (使用 ProcessModelService)
            processModelService.saveModelXml(modelId, bpmnContent);

            // 3. 部署模型
            String processDefinitionId = processModelService.deployModel(modelId);
            log.info("部署流程成功: modelId={}, 流程定义ID={}", modelId, processDefinitionId);

            log.info("BPMN文件导入成功: 模型ID={}, 流程定义ID={}", modelId, processDefinitionId);
            return processDefinitionId;
        } catch (Exception e) {
            log.error("BPMN文件导入失败: 流程定义KEY={}, 错误={}", processDefKey, e.getMessage(), e);
            throw new RuntimeException("BPMN文件导入失败: " + e.getMessage(), e);
        }
    }

    /** 从BPMN XML中提取流程定义Key */
    private String extractProcessDefinitionKey(String bpmnContent) {

        try {
            // 匹配 <process> 元素的 id 属性
            java.util.regex.Pattern pattern =
                    java.util.regex.Pattern.compile("<process[^>]*id=\"([^\"]+)\"");
            java.util.regex.Matcher matcher = pattern.matcher(bpmnContent);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception e) {
            log.warn("解析流程Key失败: {}", e.getMessage());
        }
        return null;
    }

    /** 从BPMN XML中提取流程定义名称 */
    private String extractProcessDefinitionName(String bpmnContent) {

        try {
            // 匹配 <process> 元素的 name 属性
            java.util.regex.Pattern pattern =
                    java.util.regex.Pattern.compile("<process[^>]*name=\"([^\"]+)\"");
            java.util.regex.Matcher matcher = pattern.matcher(bpmnContent);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception e) {
            log.warn("解析流程名称失败: {}", e.getMessage());
        }
        return null;
    }

    /** 从BPMN XML中提取流程分类 */
    private String extractCategory(String bpmnContent) {

        try {
            // 匹配 definitions 元素的 targetNamespace
            java.util.regex.Pattern pattern =
                    java.util.regex.Pattern.compile("targetNamespace=\"([^\"]+)\"");
            java.util.regex.Matcher matcher = pattern.matcher(bpmnContent);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception e) {
            log.warn("解析流程分类失败: {}", e.getMessage());
        }
        return null;
    }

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

        return repositoryService.getProcessDiagram(processDefinitionId);
    }

    @Override
    public InputStream getProcessInstanceDiagram(String processInstanceId) {
        log.info("获取流程实例高亮图: 实例 ID={}", processInstanceId);

        // 1. 获取流程定义 ID
        String processDefinitionId;

        // 先查运行时（进行中）
        org.flowable.engine.runtime.ProcessInstance instance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult();

        if (instance != null) {
            processDefinitionId = instance.getProcessDefinitionId();
        } else {
            // 再查历史（已结束）
            org.flowable.engine.history.HistoricProcessInstance history =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .processInstanceId(processInstanceId)
                            .singleResult();
            if (history == null) {
                throw new RuntimeException("流程实例不存在: " + processInstanceId);
            }
            processDefinitionId = history.getProcessDefinitionId();
        }

        // 2. 获取 BPMN 模型
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
        if (bpmnModel == null || bpmnModel.getLocationMap().isEmpty()) {
            log.warn("该流程定义没有图形信息 (XML 中缺少 BPMNDiagram 坐标信息)");
            return null;
        }

        // 3. 计算高亮节点
        // 3.1 当前正在执行的节点 (红色)
        List<String> currentActivityIds = new java.util.ArrayList<>();
        if (instance != null) {
            currentActivityIds = runtimeService.getActiveActivityIds(processInstanceId);
        }

        // 3.2 已经执行过的节点 (绿色)
        List<String> executedActivityIds =
                historyService
                        .createHistoricActivityInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .finished()
                        .list()
                        .stream()
                        .map(HistoricActivityInstance::getActivityId)
                        .distinct()
                        .collect(java.util.stream.Collectors.toList());

        // 4. 生成高亮图片 (严格匹配 Flowable 6.7+ 的 9 参数签名)
        ProcessEngineConfiguration config = processEngine.getProcessEngineConfiguration();
        ProcessDiagramGenerator diagramGenerator = config.getProcessDiagramGenerator();

        // 使用默认字体，如果服务器没有中文字体可能会显示方块，建议服务器安装 simsun.ttc
        return diagramGenerator.generateDiagram(
                bpmnModel,
                "png",
                currentActivityIds,
                executedActivityIds,
                "宋体",
                "宋体",
                "宋体",
                null,
                1.0,
                true);
    }

    @Override
    @Transactional
    public void activateProcessDefinition(String processDefinitionId) {

        log.info("激活流程定义: {}", processDefinitionId);
        repositoryService.activateProcessDefinitionById(processDefinitionId, true, null);
        log.info("流程定义激活成功: {}", processDefinitionId);
    }

    @Override
    @Transactional
    public void suspendProcessDefinition(String processDefinitionId) {

        log.info("挂起流程定义: {}", processDefinitionId);
        repositoryService.suspendProcessDefinitionById(processDefinitionId, true, null);
        log.info("流程定义挂起成功: {}", processDefinitionId);
    }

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

        long runningCount =
                runtimeService
                        .createProcessInstanceQuery()
                        .processDefinitionId(processDefinitionId)
                        .count();

        if (runningCount > 0) {
            throw new RuntimeException("存在运行中的流程实例，无法删除流程定义: " + processDefinitionId);
        }

        repositoryService.deleteDeployment(processDefinition.getDeploymentId(), true);
        log.info("流程定义删除成功: {}", processDefinitionId);
    }

    // ==================== 内部通用方法 ====================

    /** 通用任务审批逻辑 */
    private void doApproveTask(ApproveTaskRequest request, String processDefinitionKey) {

        log.info(
                "审批任务: 任务ID={}, 审批人ID={}, 流程={}",
                request.getTaskId(),
                request.getApproverId(),
                processDefinitionKey);

        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey(processDefinitionKey)
                        .singleResult();

        if (task == null) {
            throw new RuntimeException(
                    "任务不存在或不属于当前用户，或不是" + processDefinitionKey + "流程: " + request.getTaskId());
        }

        if (Boolean.TRUE.equals(request.getCosignature())) {
            Map<String, Object> variables =
                    CosignatureHandler.buildCosignatureVariables(
                            request.getApproverId(), request.getComment());
            CosignatureResult result =
                    cosignatureHandler.process(
                            task, request.getApproverId(), request.getComment(), variables);
            actionRecorder.recordCosignatureAction(
                    request, result.getCurrentCount(), result.getRequiredCount());
        } else {
            Map<String, Object> variables = new HashMap<>();
            variables.put("result", "pass");
            variables.put("approvalComment", request.getComment());
            variables.put("approvalAction", "APPROVE");
            taskService.complete(request.getTaskId(), variables);
            actionRecorder.recordTaskApproval(request, "APPROVE");
        }

        log.info("任务审批完成: 任务ID={}", request.getTaskId());
    }

    /** 通用任务拒绝逻辑 */
    private void doRejectTask(RejectTaskRequest request, String processDefinitionKey) {

        log.info(
                "拒绝任务: 任务ID={}, 拒绝人ID={}, 流程={}",
                request.getTaskId(),
                request.getApproverId(),
                processDefinitionKey);

        Task task =
                taskService
                        .createTaskQuery()
                        .taskId(request.getTaskId())
                        .taskAssignee(request.getApproverId().toString())
                        .processDefinitionKey(processDefinitionKey)
                        .singleResult();

        if (task == null) {
            throw new RuntimeException(
                    "任务不存在或不属于当前用户，或不是" + processDefinitionKey + "流程: " + request.getTaskId());
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("result", "reject");
        variables.put("approvalComment", request.getComment());
        variables.put("approvalAction", "REJECT");
        taskService.complete(request.getTaskId(), variables);

        log.info("任务拒绝完成: 任务ID={}", request.getTaskId());
        actionRecorder.recordTaskRejection(request);
    }

    /** 通用流程回退逻辑 */
    private void doRollbackProcess(RollbackProcessRequest request, String processDefinitionKey) {

        log.info(
                "回退流程: 流程实例ID={}, 目标节点={}, 流程={}",
                request.getProcessInstanceId(),
                request.getTargetNodeId(),
                processDefinitionKey);

        // 1. 校验流程实例存在
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在: " + request.getProcessInstanceId());
        }

        // 2. 若指定了流程KEY，则校验归属
        if (processDefinitionKey != null) {
            if (!processInstance.getProcessDefinitionKey().equals(processDefinitionKey)) {
                throw new RuntimeException("流程实例不属于指定流程: " + processDefinitionKey);
            }
        }

        actionRecorder.setRollbackVariables(request);
        actionRecorder.recordRollbackAction(request);
    }

    /** 通用流程终止逻辑 */
    private void doTerminateProcess(TerminateProcessRequest request, String processDefinitionKey) {

        log.info(
                "终止流程: 流程实例ID={}, 原因={}, 流程={}",
                request.getProcessInstanceId(),
                request.getReason(),
                processDefinitionKey);

        // 1. 校验流程实例存在
        org.flowable.engine.runtime.ProcessInstance processInstance =
                runtimeService
                        .createProcessInstanceQuery()
                        .processInstanceId(request.getProcessInstanceId())
                        .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在: " + request.getProcessInstanceId());
        }

        // 2. 若指定了流程KEY，则校验归属
        if (processDefinitionKey != null) {
            if (!processInstance.getProcessDefinitionKey().equals(processDefinitionKey)) {
                throw new RuntimeException("流程实例不属于指定流程: " + processDefinitionKey);
            }
        }

        runtimeService.deleteProcessInstance(request.getProcessInstanceId(), request.getReason());
        log.info("流程终止完成: 流程实例ID={}", request.getProcessInstanceId());
        actionRecorder.recordTerminationAction(request);
    }
}
