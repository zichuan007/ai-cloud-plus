package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import com.ai.cloud.workflow.api.dto.UserInfoDTO;

/**
 * RBAC人员系统集成服务接口 用于与现有的用户权限系统集成，获取审批人员信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface RbacIntegrationService {

    /**
     * 根据流程定义和节点获取审批用户 从RBAC系统获取配置的审批人员
     *
     * @param processDefinitionKey 流程定义KEY
     * @param nodeId 节点ID
     * @param businessData 业务数据，用于动态计算审批人
     * @return 审批用户列表
     */
    List<UserInfoDTO> getApprovalUsers(
            String processDefinitionKey, String nodeId, Map<String, Object> businessData);

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoDTO getUserById(Long userId);

    /**
     * 根据角色获取用户列表
     *
     * @param roleId 角色ID
     * @return 用户列表
     */
    List<UserInfoDTO> getUsersByRole(Long roleId);

    /**
     * 根据部门获取用户列表
     *
     * @param deptId 部门ID
     * @return 用户列表
     */
    List<UserInfoDTO> getUsersByDepartment(Long deptId);

    /**
     * 根据职位获取用户列表
     *
     * @param positionId 职位ID
     * @return 用户列表
     */
    List<UserInfoDTO> getUsersByPosition(Long positionId);

    /**
     * 验证用户权限 验证指定用户是否有权限处理指定任务
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return 是否有权限
     */
    boolean validateUserPermission(Long userId, String taskId);

    /**
     * 获取用户的动态角色 根据业务条件获取用户在特定流程中的动态角色
     *
     * @param userId 用户ID
     * @param processDefinitionKey 流程定义KEY
     * @param businessData 业务数据
     * @return 动态角色列表
     */
    List<String> getDynamicRoles(
            Long userId, String processDefinitionKey, Map<String, Object> businessData);

    /**
     * 获取指定流程节点的候选审批人 根据流程配置和业务数据计算候选审批人
     *
     * @param processDefinitionKey 流程定义KEY
     * @param nodeId 节点ID
     * @param businessData 业务数据
     * @return 候选审批人列表
     */
    List<UserInfoDTO> getCandidateApprovers(
            String processDefinitionKey, String nodeId, Map<String, Object> businessData);

    /**
     * 更新用户与流程的关联关系 当流程节点分配发生变化时，更新用户与流程的关联关系
     *
     * @param processInstanceId 流程实例ID
     * @param nodeId 节点ID
     * @param userIds 用户ID列表
     * @param relationType 关联类型（如：ASSIGNEE候选人、CANDIDATE候选者等）
     */
    void updateUserProcessRelation(
            String processInstanceId, String nodeId, List<Long> userIds, String relationType);
}
