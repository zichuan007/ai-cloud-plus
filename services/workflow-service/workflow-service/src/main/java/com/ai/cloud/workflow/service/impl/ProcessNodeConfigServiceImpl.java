package com.ai.cloud.workflow.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ai.cloud.workflow.api.dto.ProcessNodeConfigRequest;
import com.ai.cloud.workflow.dao.entity.WfApprovalGroup;
import com.ai.cloud.workflow.dao.entity.WfProcessNodeGroups;
import com.ai.cloud.workflow.dao.mapper.WfProcessNodeGroupsMapper;
import com.ai.cloud.workflow.service.ApprovalGroupService;
import com.ai.cloud.workflow.service.ProcessNodeConfigService;

import lombok.RequiredArgsConstructor;

/**
 * 流程节点配置服务实现类 提供流程节点与审批组关联配置等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class ProcessNodeConfigServiceImpl implements ProcessNodeConfigService {

    private final WfProcessNodeGroupsMapper processNodeGroupsMapper;
    private final ApprovalGroupService approvalGroupService;

    @Override
    @Transactional
    public boolean configureNodeGroups(ProcessNodeConfigRequest request) {
        // 检查流程节点配置是否已存在
        WfProcessNodeGroups existingConfig =
                processNodeGroupsMapper.selectByNodeAndGroup(
                        request.getProcessDefinitionKey(),
                        request.getNodeId(),
                        request.getApprovalGroupId());

        if (existingConfig != null) {
            // 更新现有配置
            existingConfig.setConditionExpression(request.getConditionExpression());
            existingConfig.setExecutionOrder(request.getExecutionOrder());
            existingConfig.setIsRequired(request.getIsRequired());
            existingConfig.setAutoApproveThreshold(request.getAutoApproveThreshold());
            existingConfig.setTimeoutMinutes(request.getTimeoutMinutes());
            existingConfig.setEscalationGroupId(request.getEscalationGroupId());
            existingConfig.setUpdateUserId(
                    request.getCreatedBy() != null ? request.getCreatedBy().toString() : null);

            return processNodeGroupsMapper.updateById(existingConfig) > 0;
        } else {
            // 创建新配置
            WfProcessNodeGroups config = new WfProcessNodeGroups();
            config.setProcessDefinitionKey(request.getProcessDefinitionKey());
            config.setNodeId(request.getNodeId());
            config.setNodeName(request.getNodeName());
            config.setApprovalGroupId(request.getApprovalGroupId());
            config.setConditionExpression(request.getConditionExpression());
            config.setExecutionOrder(request.getExecutionOrder());
            config.setIsRequired(request.getIsRequired());
            config.setAutoApproveThreshold(request.getAutoApproveThreshold());
            config.setTimeoutMinutes(request.getTimeoutMinutes());
            config.setEscalationGroupId(request.getEscalationGroupId());
            config.setTenantId(request.getTenantId());
            config.setCreateUserId(
                    request.getCreatedBy() != null ? request.getCreatedBy().toString() : null);

            return processNodeGroupsMapper.insert(config) > 0;
        }
    }

    @Override
    public List<WfApprovalGroup> getNodeApprovalGroups(
            String processDefinitionKey, String nodeId, Map<String, Object> businessData) {
        // 获取节点配置的审批组
        List<WfProcessNodeGroups> nodeGroups =
                processNodeGroupsMapper.selectByProcessNode(processDefinitionKey, nodeId);

        // 根据业务数据和条件表达式过滤有效的审批组
        return nodeGroups.stream()
                .filter(group -> isConditionMet(group.getConditionExpression(), businessData))
                .map(group -> approvalGroupService.getGroupById(group.getApprovalGroupId()))
                .filter(
                        group ->
                                group != null
                                        && approvalGroupService.getStatus(group.getId())
                                                == 1) // 只返回启用状态的审批组
                .collect(Collectors.toList());
    }

    @Override
    public List<WfProcessNodeGroups> getNodeGroupsByProcessDefinition(String processDefinitionKey) {

        return processNodeGroupsMapper.selectByProcessDefinition(processDefinitionKey);
    }

    @Override
    public boolean deleteNodeGroupConfig(
            String processDefinitionKey, String nodeId, Long approvalGroupId) {

        return processNodeGroupsMapper.deleteByNodeAndGroup(
                        processDefinitionKey, nodeId, approvalGroupId)
                > 0;
    }

    /** 检查条件表达式是否满足 */
    private boolean isConditionMet(String conditionExpression, Map<String, Object> businessData) {

        if (conditionExpression == null || conditionExpression.trim().isEmpty()) {
            return true; // 空条件默认满足
        }

        // 通过条件表达式处理器判断是否满足条件
        // 可以通过业务数据和条件表达式计算是否满足条件
        // 简化实现，返回true - 在实际应用中应实现具体的条件判断逻辑
        return true;
    }
}
