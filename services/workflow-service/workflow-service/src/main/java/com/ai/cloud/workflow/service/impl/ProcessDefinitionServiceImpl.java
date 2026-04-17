package com.ai.cloud.workflow.service.impl;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.image.ProcessDiagramGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.service.ProcessDefinitionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程定义管理服务实现类 专注于流程定义（ACT_RE_PROCDEF）的管理操作
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessDefinitionServiceImpl implements ProcessDefinitionService {

    private static final Logger log = LoggerFactory.getLogger(ProcessDefinitionServiceImpl.class);

    private final RepositoryService repositoryService;
    private final RuntimeService runtimeService;
    private final HistoryService historyService;
    private final ProcessEngine processEngine;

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
    public InputStream getProcessDiagram(String processDefinitionId) {
        log.info("获取流程图：流程定义 ID={}", processDefinitionId);

        ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(processDefinitionId)
                        .singleResult();

        if (processDefinition == null) {
            throw new RuntimeException("流程定义不存在：" + processDefinitionId);
        }

        return repositoryService.getProcessDiagram(processDefinitionId);
    }

    @Override
    public InputStream getProcessInstanceDiagram(String processInstanceId) {
        log.info("获取流程实例高亮图：实例 ID={}", processInstanceId);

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
            HistoricProcessInstance history =
                    historyService
                            .createHistoricProcessInstanceQuery()
                            .processInstanceId(processInstanceId)
                            .singleResult();
            if (history == null) {
                throw new RuntimeException("流程实例不存在：" + processInstanceId);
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
        List<String> currentActivityIds = new ArrayList<>();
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
                        .collect(Collectors.toList());

        // 4. 生成高亮图片
        ProcessEngineConfiguration config = processEngine.getProcessEngineConfiguration();
        ProcessDiagramGenerator diagramGenerator = config.getProcessDiagramGenerator();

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
        log.info("激活流程定义：{}", processDefinitionId);
        repositoryService.activateProcessDefinitionById(processDefinitionId, true, null);
        log.info("流程定义激活成功：{}", processDefinitionId);
    }

    @Override
    @Transactional
    public void suspendProcessDefinition(String processDefinitionId) {
        log.info("挂起流程定义：{}", processDefinitionId);
        repositoryService.suspendProcessDefinitionById(processDefinitionId, true, null);
        log.info("流程定义挂起成功：{}", processDefinitionId);
    }

    @Override
    @Transactional
    public void deleteProcessDefinition(String processDefinitionId) {
        log.info("删除流程定义：{}", processDefinitionId);

        ProcessDefinition processDefinition =
                repositoryService
                        .createProcessDefinitionQuery()
                        .processDefinitionId(processDefinitionId)
                        .singleResult();

        if (processDefinition == null) {
            throw new RuntimeException("流程定义不存在：" + processDefinitionId);
        }

        long runningCount =
                runtimeService
                        .createProcessInstanceQuery()
                        .processDefinitionId(processDefinitionId)
                        .count();

        if (runningCount > 0) {
            throw new RuntimeException("存在运行中的流程实例，无法删除流程定义：" + processDefinitionId);
        }

        repositoryService.deleteDeployment(processDefinition.getDeploymentId(), true);
        log.info("流程定义删除成功：{}", processDefinitionId);
    }
}
