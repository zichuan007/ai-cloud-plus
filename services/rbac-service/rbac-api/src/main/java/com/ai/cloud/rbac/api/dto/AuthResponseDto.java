package com.ai.cloud.rbac.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 认证响应DTO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {

    /** 访问令牌 */
    private String accessToken;

    /** 刷新令牌 */
    private String refreshToken;

    /** 令牌类型 */
    private String tokenType = "Bearer";

    /** 过期时间（秒） */
    private Long expiresIn;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 构建登录成功的响应 */
    public static AuthResponseDto loginSuccess(
            String accessToken, String refreshToken, Long expiresIn, Long userId, String username) {

        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .userId(userId)
                .username(username)
                .build();
    }

    /** 构建令牌刷新成功的响应 */
    public static AuthResponseDto refreshSuccess(String newAccessToken, Long expiresIn) {

        return AuthResponseDto.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }
}
