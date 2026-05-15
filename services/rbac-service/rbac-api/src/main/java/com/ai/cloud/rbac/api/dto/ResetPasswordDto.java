package com.ai.cloud.rbac.api.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 重置密码请求DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Data
public class ResetPasswordDto {

    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    private String password;
}
