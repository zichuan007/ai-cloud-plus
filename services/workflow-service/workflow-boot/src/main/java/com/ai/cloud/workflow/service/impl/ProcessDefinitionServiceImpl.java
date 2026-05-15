package com.ai.cloud.workflow.service.impl;

import java.io.InputStream;
import java.util.List;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.gateway.ProcessEngineGateway;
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

    private final RepositoryService repositoryService;
    private final RuntimeService runtimeService;
    private final ProcessEngineGateway gateway;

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
        return gateway.generateProcessInstanceDiagram(processInstanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateProcessDefinition(String processDefinitionId) {
        log.info("激活流程定义：{}", processDefinitionId);
        repositoryService.activateProcessDefinitionById(processDefinitionId, true, null);
        log.info("流程定义激活成功：{}", processDefinitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void suspendProcessDefinition(String processDefinitionId) {
        log.info("挂起流程定义：{}", processDefinitionId);
        repositoryService.suspendProcessDefinitionById(processDefinitionId, true, null);
        log.info("流程定义挂起成功：{}", processDefinitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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
