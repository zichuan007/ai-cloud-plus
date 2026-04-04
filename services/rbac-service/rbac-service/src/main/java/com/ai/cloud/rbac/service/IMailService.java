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

    CompletableFuture<Boolean> sendForgotPasswordCode(String to, String code);

    CompletableFuture<Boolean> sendPasswordResetSuccess(String to, String username);
}
