package com.ai.cloud.rbac.api.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.api.dto.UserDto;

/**
 * 用户服务Feign Client 提供用户相关远程调用接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@FeignClient(
        name = "rbac-service",
        path = "/rbac/users",
        fallbackFactory = UserClientFallbackFactory.class)
public interface IUserClient {

    @PostMapping("/update-password")
    EnhancedResult<Boolean> updatePassword(@RequestBody UpdatePasswordDto updatePasswordDto);

    @GetMapping("/{id}")
    EnhancedResult<UserDto> getUserById(@PathVariable("id") Long id);

    @GetMapping("/username/{username}")
    EnhancedResult<UserDto> getUserByUsername(@PathVariable("username") String username);

    @GetMapping("/exists")
    EnhancedResult<Boolean> checkUserExists(
            @RequestParam("username") String username,
            @RequestParam(value = "email", required = false) String email);

    /** 批量查询用户 (供工作流引擎审批组配人使用) */
    @PostMapping("/batch-query")
    EnhancedResult<List<UserDto>> batchQueryUsers(@RequestBody List<Long> userIds);
}
