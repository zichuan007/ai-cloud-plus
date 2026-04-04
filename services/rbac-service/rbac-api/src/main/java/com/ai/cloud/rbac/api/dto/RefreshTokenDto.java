package com.ai.cloud.rbac.api.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 刷新令牌DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
public class RefreshTokenDto {

    /** 当前令牌 */
    @NotBlank(message = "令牌不能为空")
    private String token;
}
