package com.ai.cloud.rbac.api.dto;

import lombok.Data;

/**
 * 刷新令牌请求体
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
public class RefreshRequest {
    /** 旧的刷新令牌 */
    private String refreshToken;

    /** 设备指纹 (User-Agent + IP 摘要) */
    private String deviceFingerprint;
}
