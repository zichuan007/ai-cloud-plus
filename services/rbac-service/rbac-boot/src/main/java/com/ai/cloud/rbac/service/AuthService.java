package com.ai.cloud.rbac.service;

import com.ai.cloud.rbac.api.dto.AuthResponseDto;
import com.ai.cloud.rbac.api.dto.LoginDto;

/**
 * 认证服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginDto 登录参数
     * @param deviceFingerprint 设备指纹
     * @return 认证响应
     * @author libin
     * @date 2026-05-14
     */
    AuthResponseDto login(LoginDto loginDto, String deviceFingerprint);

    /**
     * 用户登出
     *
     * @param token 访问令牌
     * @author libin
     * @date 2026-05-14
     */
    void logout(String token);
}
