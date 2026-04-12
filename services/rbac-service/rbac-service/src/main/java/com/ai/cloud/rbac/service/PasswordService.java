package com.ai.cloud.rbac.service;

import org.springframework.stereotype.Service;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码服务 统一管理系统内所有密码加密与校验逻辑，消除多处直接调用 BCrypt 导致的代码分散问题
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Service
public class PasswordService {

    /**
     * 加密密码
     *
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /**
     * 校验密码
     *
     * @param rawPassword 明文密码
     * @param hashedPassword 加密后的密码
     * @return 是否匹配
     */
    public boolean matches(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }

    /**
     * 判断是否为已加密的密码 (以 $2a$ 开头)
     *
     * @param password 密码字符串
     * @return 是否已加密
     */
    public boolean isEncoded(String password) {
        return password != null && password.startsWith("$2a$");
    }
}
