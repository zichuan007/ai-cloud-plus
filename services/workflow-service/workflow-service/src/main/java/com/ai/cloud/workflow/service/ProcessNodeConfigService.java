package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import com.ai.cloud.workflow.api.dto.ProcessNodeConfigRequest;
import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfProcessNodeGroups;

/**
 * 流程节点配置服务接口 提供流程节点与审批组关联配置等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface ProcessNodeConfigService {

    /**
     * 配置流程节点审批组
     *
     * @param request 节点配置请求
     * @return 是否成功
     */
    boolean configureNodeGroups(ProcessNodeConfigRequest request);

    /**
     * 获取流程节点的审批组列表
     *
     * @param processDefinitionKey 流程定义Key
     * @param nodeId 节点ID
     * @param businessData 业务数据
     * @return 审批组列表
     */
    List<WfApprovalGroup> getNodeApprovalGroups(
            String processDefinitionKey, String nodeId, Map<String, Object> businessData);

    /**
     * 根据流程定义获取节点审批组配置
     *
     * @param processDefinitionKey 流程定义Key
     * @return 节点审批组配置列表
     */
    List<WfProcessNodeGroups> getNodeGroupsByProcessDefinition(String processDefinitionKey);

    /**
     * 删除流程节点审批组配置
     *
     * @param processDefinitionKey 流程定义Key
     * @param nodeId 节点ID
     * @param approvalGroupId 审批组ID
     * @return 是否成功
     */
    boolean deleteNodeGroupConfig(String processDefinitionKey, String nodeId, Long approvalGroupId);
}
