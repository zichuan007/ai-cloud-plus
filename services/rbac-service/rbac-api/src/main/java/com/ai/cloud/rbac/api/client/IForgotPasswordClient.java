package com.ai.cloud.rbac.api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.rbac.api.dto.ForgotPasswordDto;
import com.ai.cloud.rbac.api.dto.SendCodeDto;

/**
 * 忘记密码服务Feign Client 提供忘记密码相关远程调用接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@FeignClient(name = "rbac-service", path = "/forgot-password")
public interface IForgotPasswordClient {

    @PostMapping("/send-code")
    SingleResponse<Boolean> sendCode(@RequestBody SendCodeDto sendCodeDto);

    @PostMapping("/reset")
    SingleResponse<Boolean> resetPassword(@RequestBody ForgotPasswordDto forgotPasswordDto);
}
