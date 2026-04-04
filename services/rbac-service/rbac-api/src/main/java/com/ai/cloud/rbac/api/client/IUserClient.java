package com.ai.cloud.rbac.api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.rbac.api.dto.RegisterDto;
import com.ai.cloud.rbac.api.dto.UpdatePasswordDto;
import com.ai.cloud.rbac.api.dto.UserDto;

/**
 * 用户服务Feign Client 提供用户相关远程调用接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@FeignClient(name = "rbac-service", path = "/users")
public interface IUserClient {

    @PostMapping("/register")
    SingleResponse<UserDto> register(@RequestBody RegisterDto registerDto);

    @PostMapping("/update-password")
    SingleResponse<Boolean> updatePassword(@RequestBody UpdatePasswordDto updatePasswordDto);

    @GetMapping("/{id}")
    SingleResponse<UserDto> getUserById(@PathVariable("id") Long id);

    @GetMapping("/username/{username}")
    SingleResponse<UserDto> getUserByUsername(@PathVariable("username") String username);

    @GetMapping("/exists")
    SingleResponse<Boolean> checkUserExists(
            @RequestParam("username") String username,
            @RequestParam(value = "email", required = false) String email);
}
