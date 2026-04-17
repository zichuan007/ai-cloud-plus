package com.ai.cloud.workflow.service;

import java.io.InputStream;
import java.util.List;

import org.flowable.engine.repository.ProcessDefinition;

/**
 * 流程定义管理服务接口 专门负责流程定义（ACT_RE_PROCDEF）的生命周期管理（激活、挂起、删除、图表获取）
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
public interface ProcessDefinitionService {

    /**
     * 获取所有流程定义
     *
     * @return 流程定义列表
     */
    List<ProcessDefinition> getAllProcessDefinitions();

    /**
     * 获取流程图
     *
     * @param processDefinitionId 流程定义 ID
     * @return 流程图输入流
     */
    InputStream getProcessDiagram(String processDefinitionId);

    /**
     * 获取流程实例高亮运行图
     *
     * @param processInstanceId 流程实例 ID
     * @return 高亮流程图输入流
     */
    InputStream getProcessInstanceDiagram(String processInstanceId);

    /**
     * 激活流程定义
     *
     * @param processDefinitionId 流程定义 ID
     */
    void activateProcessDefinition(String processDefinitionId);

    /**
     * 挂起流程定义
     *
     * @param processDefinitionId 流程定义 ID
     */
    void suspendProcessDefinition(String processDefinitionId);

    /**
     * 删除流程定义
     *
     * @param processDefinitionId 流程定义 ID
     */
    void deleteProcessDefinition(String processDefinitionId);
}
