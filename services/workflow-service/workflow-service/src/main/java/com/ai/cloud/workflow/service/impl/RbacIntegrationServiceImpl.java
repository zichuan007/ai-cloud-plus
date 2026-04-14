package com.ai.cloud.workflow.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.workflow.api.dto.UserInfoDTO;
import com.ai.cloud.workflow.client.UserInfoServiceClient;
import com.ai.cloud.workflow.service.RbacIntegrationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * RBAC人员系统集成服务实现类 (V2.0 精简版) 通过 Feign 调用 RBAC 服务获取用户信息 V2.0 架构下，审批人解析由 AssigneeStrategyFactory
 * 策略工厂负责
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RbacIntegrationServiceImpl implements RbacIntegrationService {

    private final UserInfoServiceClient userInfoServiceClient;

    @Override
    public UserInfoDTO getUserById(Long userId) {
        log.debug("获取用户信息: 用户ID={}", userId);
        try {
            UserDto dto = userInfoServiceClient.getUserById(userId);
            if (dto != null) {
                return UserInfoDTO.builder()
                        .id(dto.getId())
                        .username(dto.getUsername())
                        .nickname(dto.getNickname())
                        .email(dto.getEmail())
                        .phone(dto.getPhone())
                        .deptId(dto.getDepartmentId())
                        .status(dto.getStatus())
                        .build();
            }
        } catch (Exception e) {
            log.error("获取用户信息失败: userId={}", userId, e);
        }
        return null;
    }

    @Override
    public List<UserInfoDTO> getUsersByRole(Long roleId) {
        log.debug("根据角色获取用户: 角色ID={}", roleId);
        try {
            List<UserDto> users = userInfoServiceClient.getUsersByRole(roleId);
            if (users != null && !users.isEmpty()) {
                return users.stream()
                        .map(
                                dto ->
                                        UserInfoDTO.builder()
                                                .id(dto.getId())
                                                .username(dto.getUsername())
                                                .nickname(dto.getNickname())
                                                .email(dto.getEmail())
                                                .phone(dto.getPhone())
                                                .deptId(dto.getDepartmentId())
                                                .status(dto.getStatus())
                                                .build())
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("根据角色获取用户失败: roleId={}", roleId, e);
        }
        return new ArrayList<>();
    }

    @Override
    public List<UserInfoDTO> getUsersByDepartment(Long deptId) {
        log.debug("根据部门获取用户: 部门ID={}", deptId);
        try {
            List<UserDto> users = userInfoServiceClient.getUsersByDepartment(deptId);
            if (users != null && !users.isEmpty()) {
                return users.stream()
                        .map(
                                dto ->
                                        UserInfoDTO.builder()
                                                .id(dto.getId())
                                                .username(dto.getUsername())
                                                .nickname(dto.getNickname())
                                                .email(dto.getEmail())
                                                .phone(dto.getPhone())
                                                .deptId(dto.getDepartmentId())
                                                .status(dto.getStatus())
                                                .build())
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("根据部门获取用户失败: deptId={}", deptId, e);
        }
        return new ArrayList<>();
    }
}
