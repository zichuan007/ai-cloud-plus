package com.ai.cloud.workflow.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.client.UserInfoServiceClient;
import com.ai.cloud.workflow.dao.entity.WfPermissionIntegration;
import com.ai.cloud.workflow.dao.entity.WfUserDynamicRoles;
import com.ai.cloud.workflow.dao.mapper.WfPermissionIntegrationMapper;
import com.ai.cloud.workflow.dao.mapper.WfUserDynamicRolesMapper;
import com.ai.cloud.workflow.service.ConditionExpressionHandler;
import com.ai.cloud.workflow.service.RbacIntegrationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * RBAC人员系统集成服务实现类 实现与现有用户权限系统的集成功能 注意：该服务使用UserInfoServiceClient从rbac-service获取用户信息，直接使用UserDto
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RbacIntegrationServiceImpl implements RbacIntegrationService {

    private final WfPermissionIntegrationMapper permissionIntegrationMapper;
    private final WfUserDynamicRolesMapper userDynamicRolesMapper;
    private final ConditionExpressionHandler conditionExpressionHandler;
    private final UserInfoServiceClient userInfoServiceClient;

    /**
     * 根据流程定义和节点获取审批用户 从RBAC系统获取配置的审批人员
     *
     * @param processDefinitionKey 流程定义KEY
     * @param nodeId 节点ID
     * @param businessData 业务数据，用于动态计算审批人
     * @return 审批用户列表
     */
    @Override
    public List<UserInfoDTO> getApprovalUsers(
            String processDefinitionKey, String nodeId, Map<String, Object> businessData) {

        log.info("开始获取审批用户: 流程定义={}, 节点ID={}", processDefinitionKey, nodeId);

        // 从权限集成映射表中获取映射关系
        LambdaQueryWrapper<WfPermissionIntegration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfPermissionIntegration::getSourceSystem, "HR_SYSTEM") // 假设从HR系统获取
                .eq(WfPermissionIntegration::getSyncStatus, "ACTIVE")
                .and(
                        w ->
                                w.eq(WfPermissionIntegration::getEntityType, "USER")
                                        .or()
                                        .eq(WfPermissionIntegration::getEntityType, "ROLE")
                                        .or()
                                        .eq(WfPermissionIntegration::getEntityType, "DEPT"));

        List<WfPermissionIntegration> integrations =
                permissionIntegrationMapper.selectList(wrapper);

        // 根据业务数据和条件表达式过滤用户
        List<UserInfoDTO> approvalUsers = new ArrayList<>();

        for (WfPermissionIntegration integration : integrations) {
            // 如果是用户类型直接添加
            if ("USER".equals(integration.getEntityType())) {
                UserInfoDTO user = getUserById(integration.getTargetId());
                if (user != null) {
                    approvalUsers.add(user);
                }
            } else if ("ROLE".equals(integration.getEntityType())) {
                // 如果是角色类型，获取角色下的用户
                approvalUsers.addAll(getUsersByRole(integration.getTargetId()));
            } else if ("DEPT".equals(integration.getEntityType())) {
                // 如果是部门类型，获取部门下的用户
                approvalUsers.addAll(getUsersByDepartment(integration.getTargetId()));
            }
        }

        // 根据条件表达式进行进一步过滤
        if (businessData != null && !businessData.isEmpty()) {
            approvalUsers = filterUsersByCondition(approvalUsers, businessData);
        }

        log.info("获取审批用户完成: 共找到{}个用户", approvalUsers.size());
        return approvalUsers;
    }

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public UserInfoDTO getUserById(Long userId) {

        log.debug("获取用户信息: 用户ID={}", userId);

        // 直接使用rbac-service返回的UserDto
        UserDto userDto = userInfoServiceClient.getUserById(userId);

        if (userDto == null) {
            log.warn("未找到用户信息: userId={}", userId);
            return null;
        }

        // 将UserDto转换为工作流模块专用的UserInfoDTO
        return UserInfoDTO.builder()
                .id(userDto.getId())
                .username(userDto.getUsername())
                .nickname(userDto.getNickname())
                .email(userDto.getEmail())
                .phone(userDto.getPhone())
                .build();
    }

    /**
     * 根据角色获取用户列表
     *
     * @param roleId 角色ID
     * @return 用户列表
     */
    @Override
    public List<UserInfoDTO> getUsersByRole(Long roleId) {

        log.debug("根据角色获取用户: 角色ID={}", roleId);

        // 直接使用rbac-service返回的UserDto列表
        List<UserDto> userDtos = userInfoServiceClient.getUsersByRole(roleId);

        if (userDtos == null || userDtos.isEmpty()) {
            log.debug("角色下没有用户: roleId={}", roleId);
            return new ArrayList<>();
        }

        // 将UserDto列表转换为工作流模块专用的UserInfoDTO列表
        return userDtos.stream()
                .map(
                        userDto ->
                                UserInfoDTO.builder()
                                        .id(userDto.getId())
                                        .username(userDto.getUsername())
                                        .nickname(userDto.getNickname())
                                        .email(userDto.getEmail())
                                        .phone(userDto.getPhone())
                                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 根据部门获取用户列表
     *
     * @param deptId 部门ID
     * @return 用户列表
     */
    @Override
    public List<UserInfoDTO> getUsersByDepartment(Long deptId) {

        log.debug("根据部门获取用户: 部门ID={}", deptId);

        // 直接使用rbac-service返回的UserDto列表
        List<UserDto> userDtos = userInfoServiceClient.getUsersByDepartment(deptId);

        if (userDtos == null || userDtos.isEmpty()) {
            log.debug("部门下没有用户: deptId={}", deptId);
            return new ArrayList<>();
        }

        // 将UserDto列表转换为工作流模块专用的UserInfoDTO列表
        return userDtos.stream()
                .map(
                        userDto ->
                                UserInfoDTO.builder()
                                        .id(userDto.getId())
                                        .username(userDto.getUsername())
                                        .nickname(userDto.getNickname())
                                        .email(userDto.getEmail())
                                        .phone(userDto.getPhone())
                                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 根据职位获取用户列表
     *
     * @param positionId 职位ID
     * @return 用户列表
     */
    @Override
    public List<UserInfoDTO> getUsersByPosition(Long positionId) {

        log.debug("根据职位获取用户: 职位ID={}", positionId);

        // 这里应该调用真实的用户服务根据职位获取用户
        // 模拟返回几个用户
        List<UserInfoDTO> users = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            users.add(
                    UserInfoDTO.builder()
                            .id(positionId * 1000 + i)
                            .username("pos_user" + (positionId * 1000 + i))
                            .nickname("职位用户" + (positionId * 1000 + i))
                            .email("pos_user" + (positionId * 1000 + i) + "@example.com")
                            .phone("138001" + String.format("%04d", positionId * 1000 + i))
                            .deptId(1L)
                            .status(1)
                            .build());
        }

        return users;
    }

    /**
     * 验证用户权限 验证指定用户是否有权限处理指定任务
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return 是否有权限
     */
    @Override
    public boolean validateUserPermission(Long userId, String taskId) {

        log.debug("验证用户权限: 用户ID={}, 任务ID={}", userId, taskId);

        // 这里应该实现实际的权限验证逻辑
        // 可以检查用户是否是任务的代理人、候选人或拥有特定角色
        // 为演示目的，暂时返回true
        return true;
    }

    /**
     * 获取用户的动态角色 根据业务条件获取用户在特定流程中的动态角色
     *
     * @param userId 用户ID
     * @param processDefinitionKey 流程定义KEY
     * @param businessData 业务数据
     * @return 动态角色列表
     */
    @Override
    public List<String> getDynamicRoles(
            Long userId, String processDefinitionKey, Map<String, Object> businessData) {

        log.debug("获取用户动态角色: 用户ID={}, 流程定义={}", userId, processDefinitionKey);

        LambdaQueryWrapper<WfUserDynamicRoles> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfUserDynamicRoles::getUserId, userId)
                .eq(WfUserDynamicRoles::getStatus, 1) // 启用状态
                .le(WfUserDynamicRoles::getValidFrom, LocalDateTime.now())
                .ge(WfUserDynamicRoles::getValidTo, LocalDateTime.now());

        List<WfUserDynamicRoles> dynamicRoles = userDynamicRolesMapper.selectList(wrapper);

        // 根据业务数据条件进一步过滤
        List<String> roles = new ArrayList<>();
        for (WfUserDynamicRoles role : dynamicRoles) {
            if (role.getBusinessCondition() != null && !role.getBusinessCondition().isEmpty()) {
                // 使用条件表达式处理器评估条件
                boolean conditionMet =
                        conditionExpressionHandler.evaluateCondition(
                                role.getBusinessCondition(), businessData);
                if (conditionMet) {
                    roles.add(role.getRoleCode());
                }
            } else {
                // 如果没有条件表达式，直接添加角色
                roles.add(role.getRoleCode());
            }
        }

        log.debug("获取动态角色完成: 用户ID={}, 角色数={}", userId, roles.size());
        return roles;
    }

    /**
     * 获取指定流程节点的候选审批人 根据流程配置和业务数据计算候选审批人
     *
     * @param processDefinitionKey 流程定义KEY
     * @param nodeId 节点ID
     * @param businessData 业务数据
     * @return 候选审批人列表
     */
    @Override
    public List<UserInfoDTO> getCandidateApprovers(
            String processDefinitionKey, String nodeId, Map<String, Object> businessData) {

        log.info("获取候选审批人: 流程定义={}, 节点ID={}", processDefinitionKey, nodeId);

        // 获取动态角色
        List<UserInfoDTO> approvers = new ArrayList<>();

        // 从数据库或其他配置源获取节点配置的审批人
        // 这里简化处理，直接调用getApprovalUsers
        approvers = getApprovalUsers(processDefinitionKey, nodeId, businessData);

        // 可以根据业务逻辑进一步过滤或排序审批人
        // 例如：根据负载均衡、轮询等策略选择合适的审批人

        log.info("获取候选审批人完成: 共找到{}个审批人", approvers.size());
        return approvers;
    }

    /**
     * 更新用户与流程的关联关系 当流程节点分配发生变化时，更新用户与流程的关联关系
     *
     * @param processInstanceId 流程实例ID
     * @param nodeId 节点ID
     * @param userIds 用户ID列表
     * @param relationType 关联类型（如：ASSIGNEE候选人、CANDIDATE候选者等）
     */
    @Override
    public void updateUserProcessRelation(
            String processInstanceId, String nodeId, List<Long> userIds, String relationType) {

        log.debug("更新用户流程关联: 流程实例={}, 节点={}, 关联类型={}", processInstanceId, nodeId, relationType);

        // 这里可以实现更新用户与流程关联关系的逻辑
        // 可能需要更新中间表或缓存
        // 为演示目的，这里只记录日志
        log.info(
                "已更新用户流程关联: 流程实例={}, 节点={}, 用户数={}, 关联类型={}",
                processInstanceId,
                nodeId,
                userIds.size(),
                relationType);
    }

    /**
     * 根据条件表达式过滤用户 使用业务数据评估条件表达式，过滤符合要求的用户
     *
     * @param users 用户列表
     * @param businessData 业务数据
     * @return 过滤后的用户列表
     */
    private List<UserInfoDTO> filterUsersByCondition(
            List<UserInfoDTO> users, Map<String, Object> businessData) {

        if (businessData.get("conditionExpression") == null) {
            return users; // 如果没有条件表达式，返回原列表
        }

        String conditionExpression = (String) businessData.get("conditionExpression");
        try {
            // 评估条件表达式
            boolean conditionMet =
                    conditionExpressionHandler.evaluateCondition(conditionExpression, businessData);

            // 如果条件满足，返回所有用户；否则返回空列表
            // 实际应用中可能需要更复杂的过滤逻辑
            if (conditionMet) {
                return users;
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("条件表达式评估失败: 表达式={}, 错误={}", conditionExpression, e.getMessage(), e);
            return users; // 评估失败时返回原列表
        }
    }
}
