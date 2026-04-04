package com.ai.cloud.rbac.api.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 登录请求DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
public class LoginDto {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
