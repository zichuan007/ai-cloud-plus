package com.ai.cloud.rbac.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.rbac.service.ISysSystemConfigService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 系统配置控制器
 *
 * @author libin
 * @version V2.0
 * @since 2026-05-14
 */
@Slf4j
@RestController
@RequestMapping("/rbac/system/configs")
@RequiredArgsConstructor
public class SystemConfigController {

    private final ISysSystemConfigService systemConfigService;

    /**
     * 获取系统配置（按分组，敏感字段脱敏）
     *
     * @return 分组配置
     */
    @GetMapping
    public EnhancedResult<Map<String, Map<String, Object>>> getConfigs() {
        return EnhancedResult.success(systemConfigService.getAllGroupedConfigs());
    }

    /**
     * 保存系统配置
     *
     * @param configs 配置键值对
     * @return 操作结果
     */
    @PostMapping
    @OperationLog(module = "系统配置", type = OperationLog.OperationType.UPDATE, description = "保存系统配置")
    public EnhancedResult<Void> saveConfigs(@RequestBody Map<String, Object> configs) {
        systemConfigService.saveConfigs(configs);
        return EnhancedResult.success(null);
    }

    /**
     * 测试邮件配置
     *
     * @param emailConfig 邮件配置
     * @return 测试结果
     */
    @PostMapping("/test-email")
    @OperationLog(module = "系统配置", type = OperationLog.OperationType.OTHER, description = "测试邮件配置")
    public EnhancedResult<Void> testEmailConfig(@RequestBody Map<String, Object> emailConfig) {
        String smtpHost = (String) emailConfig.get("smtpHost");
        String fromEmail = (String) emailConfig.get("fromEmail");

        if (smtpHost == null || smtpHost.isEmpty()) {
            return EnhancedResult.error("SMTP服务器不能为空");
        }
        if (fromEmail == null || fromEmail.isEmpty()) {
            return EnhancedResult.error("发件人邮箱不能为空");
        }

        log.info("邮件配置验证通过: smtpHost={}, fromEmail={}", smtpHost, fromEmail);
        return EnhancedResult.success(null);
    }

    /**
     * 测试短信配置
     *
     * @param smsConfig 短信配置
     * @return 测试结果
     */
    @PostMapping("/test-sms")
    @OperationLog(module = "系统配置", type = OperationLog.OperationType.OTHER, description = "测试短信配置")
    public EnhancedResult<Void> testSmsConfig(@RequestBody Map<String, Object> smsConfig) {
        String accessKey = (String) smsConfig.get("accessKey");
        String secretKey = (String) smsConfig.get("secretKey");
        String signName = (String) smsConfig.get("signName");

        if (accessKey == null || accessKey.isEmpty()) {
            return EnhancedResult.error("AccessKey不能为空");
        }
        if (secretKey == null || secretKey.isEmpty()) {
            return EnhancedResult.error("SecretKey不能为空");
        }
        if (signName == null || signName.isEmpty()) {
            return EnhancedResult.error("签名不能为空");
        }

        log.info("短信配置验证通过: provider={}, signName={}", smsConfig.get("provider"), signName);
        return EnhancedResult.success(null);
    }
}
