package com.ai.cloud.workflow.service;

import java.util.List;

import com.ai.cloud.workflow.api.dto.UserInfoDTO;

/**
 * RBAC人员系统集成服务接口 (V2.0 精简版) 通过 Feign 调用 RBAC 服务获取用户信息 V2.0 架构下，审批人解析由 AssigneeStrategyFactory
 * 策略工厂负责
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
public interface RbacIntegrationService {

    /** 根据用户ID获取用户信息 */
    UserInfoDTO getUserById(Long userId);

    /** 根据角色获取用户列表 */
    List<UserInfoDTO> getUsersByRole(Long roleId);

    /** 根据部门获取用户列表 */
    List<UserInfoDTO> getUsersByDepartment(Long deptId);
}
