package com.ai.cloud.workflow.client;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.api.client.IUserClient;
import com.ai.cloud.rbac.api.dto.UserDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户信息服务客户端 统一管理与其他服务的用户信息交互 通过Feign调用rbac-service获取用户信息 直接使用rbac-api提供的UserDto实体类，避免不必要的转换
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserInfoServiceClient {

    private final IUserClient userClient;

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    public UserDto getUserById(Long userId) {

        log.debug("调用用户服务获取用户信息: userId={}", userId);

        try {
            EnhancedResult<UserDto> response = userClient.getUserById(userId);
            if (response != null && response.getData() != null) {
                return response.getData();
            } else {
                log.warn("无法获取用户信息: userId={}, 响应={}", userId, response);
                return null;
            }
        } catch (Exception e) {
            log.error("调用用户服务失败: userId={}, 错误={}", userId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 根据用户ID列表批量获取用户信息
     *
     * @param userIds 用户ID列表
     * @return 用户信息列表
     */
    public List<UserDto> getUsersByIds(List<Long> userIds) {

        log.debug("批量获取用户信息: userIds={}", userIds);

        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            EnhancedResult<List<UserDto>> response = userClient.batchQueryUsers(userIds);
            if (response != null && response.getData() != null) {
                return response.getData();
            } else {
                log.warn("批量获取用户信息失败: userIds={}, 响应={}", userIds, response);
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("批量调用用户服务失败: userIds={}, 错误={}", userIds, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * 根据角色获取用户列表
     *
     * @param roleId 角色ID
     * @return 用户列表
     */
    public List<UserDto> getUsersByRole(Long roleId) {

        log.debug("根据角色获取用户: roleId={}", roleId);
        log.warn("当前用户服务API可能不支持直接根据角色获取用户，请确认用户服务是否提供此功能");
        return Collections.emptyList();
    }

    /**
     * 根据部门获取用户列表
     *
     * @param deptId 部门ID
     * @return 用户列表
     */
    public List<UserDto> getUsersByDepartment(Long deptId) {

        log.debug("根据部门获取用户: deptId={}", deptId);
        log.warn("当前用户服务API可能不支持直接根据部门获取用户，请确认用户服务是否提供此功能");
        return Collections.emptyList();
    }

}
