package com.ai.cloud.rbac.api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;
import com.ai.cloud.rbac.api.dto.RefreshTokenDto;

/**
 * 认证服务Feign Client 提供认证相关远程调用接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@FeignClient(name = "rbac-service", path = "/auth")
public interface IAuthClient {

    @PostMapping("/login")
    EnhancedResult<AuthResponseDto> login(@RequestBody LoginDto loginDto);

    @PostMapping("/refresh")
    EnhancedResult<AuthResponseDto> refresh(@RequestBody RefreshTokenDto refreshTokenDto);

    @PostMapping("/logout")
    EnhancedResult<Boolean> logout(@RequestHeader("Authorization") String token);
}
