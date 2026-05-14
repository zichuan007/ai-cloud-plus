package com.ai.cloud.rbac.service;

import java.util.concurrent.CompletableFuture;

/**
 * 邮件服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface IMailService {

    /**
     * 发送忘记密码验证码邮件
     *
     * @param to 收件人邮箱
     * @param code 验证码
     * @return 发送结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    CompletableFuture<Boolean> sendForgotPasswordCode(String to, String code);

    /**
     * 发送密码重置成功通知邮件
     *
     * @param to 收件人邮箱
     * @param username 用户名
     * @return 发送结果
     * @author libin
     * @date 2026-04-17 00:00
     */
    CompletableFuture<Boolean> sendPasswordResetSuccess(String to, String username);
}
