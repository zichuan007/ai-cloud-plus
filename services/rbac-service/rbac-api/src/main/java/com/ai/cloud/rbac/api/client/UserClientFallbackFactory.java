package com.ai.cloud.rbac.api.client;

import java.util.List;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.api.dto.UserDto;

import lombok.extern.slf4j.Slf4j;

/**
 * IUserClient Feign 降级工厂
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Component
public class UserClientFallbackFactory implements FallbackFactory<IUserClient> {

    @Override
    public IUserClient create(Throwable cause) {
        log.error("rbac-service IUserClient 调用失败，触发降级: {}", cause.getMessage());
        return new IUserClient() {
            @Override
            public EnhancedResult<Boolean> updatePassword(UpdatePasswordDto updatePasswordDto) {
                return EnhancedResult.error(503, "用户服务不可用，密码修改失败");
            }

            @Override
            public EnhancedResult<UserDto> getUserById(Long id) {
                return EnhancedResult.error(503, "用户服务不可用，无法查询用户");
            }

            @Override
            public EnhancedResult<UserDto> getUserByUsername(String username) {
                return EnhancedResult.error(503, "用户服务不可用，无法查询用户");
            }

            @Override
            public EnhancedResult<Boolean> checkUserExists(String username, String email) {
                return EnhancedResult.error(503, "用户服务不可用，无法检查用户");
            }

            @Override
            public EnhancedResult<List<UserDto>> batchQueryUsers(List<Long> userIds) {
                return EnhancedResult.error(503, "用户服务不可用，无法批量查询用户");
            }
        };
    }
}
