package com.ai.cloud.workflow.api.client;

import java.util.List;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.workflow.api.dto.RbacUserDto;

import lombok.extern.slf4j.Slf4j;

/**
 * IRbacUserClient Feign 降级工厂
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Component
public class RbacUserClientFallbackFactory implements FallbackFactory<IRbacUserClient> {

    @Override
    public IRbacUserClient create(Throwable cause) {
        log.error("rbac-service IRbacUserClient 调用失败，触发降级: {}", cause.getMessage());
        return new IRbacUserClient() {
            @Override
            public EnhancedResult<RbacUserDto> getUserById(Long id) {
                return EnhancedResult.error(503, "用户服务不可用，无法查询用户");
            }

            @Override
            public EnhancedResult<RbacUserDto> getUserByUsername(String username) {
                return EnhancedResult.error(503, "用户服务不可用，无法查询用户");
            }

            @Override
            public EnhancedResult<List<RbacUserDto>> batchGetUsers(List<Long> userIds) {
                return EnhancedResult.error(503, "用户服务不可用，无法批量查询用户");
            }

            @Override
            public EnhancedResult<List<RbacUserDto>> getUsersByRoleIds(List<Long> roleIds) {
                return EnhancedResult.error(503, "用户服务不可用，无法查询角色用户");
            }

            @Override
            public EnhancedResult<RbacUserDto> getDeptLeader(Long userId, int level) {
                return EnhancedResult.error(503, "用户服务不可用，无法查询部门主管");
            }
        };
    }
}
