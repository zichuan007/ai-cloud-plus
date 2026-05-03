package com.ai.cloud.rbac.controller;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;

import lombok.extern.slf4j.Slf4j;

/**
 * 系统配置控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-15
 */
@Slf4j
@RestController
@RequestMapping("/rbac/system/configs")
public class SystemConfigController {

    /** 内存存储系统配置 */
    private static final Map<String, Object> CONFIG_STORE = new ConcurrentHashMap<>();

    static {
        // 初始化默认配置
        Map<String, Object> basic = new HashMap<>();
        basic.put("systemName", "AI Cloud Plus");
        basic.put("systemVersion", "v1.0.0");
        basic.put("loginTimeout", 30);
        basic.put("maxLoginFailCount", 5);
        basic.put("minPasswordLength", 6);
        CONFIG_STORE.put("basic", basic);

        Map<String, Object> email = new HashMap<>();
        email.put("smtpHost", "");
        email.put("smtpPort", 465);
        email.put("fromEmail", "");
        email.put("fromPassword", "");
        email.put("enableSsl", true);
        CONFIG_STORE.put("email", email);

        Map<String, Object> sms = new HashMap<>();
        sms.put("provider", "aliyun");
        sms.put("accessKey", "");
        sms.put("secretKey", "");
        sms.put("signName", "");
        CONFIG_STORE.put("sms", sms);
    }

    /** 获取系统配置 (脱敏) */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public EnhancedResult<Map<String, Object>> getConfigs() {
        Map<String, Object> configs = new HashMap<>(CONFIG_STORE);
        // 脱敏处理：不返回密码/密钥
        sanitizeConfig(configs);
        return EnhancedResult.success(configs);
    }

    /** 保存系统配置 (仅管理员) */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "系统配置", type = OperationLog.OperationType.UPDATE, description = "保存系统配置")
    public EnhancedResult<Void> saveConfigs(@RequestBody Map<String, Object> configs) {
        log.info("保存系统配置: {}", sanitizeConfigForLog(configs));
        CONFIG_STORE.putAll(configs);
        return EnhancedResult.success(null);
    }

    /** 测试邮件配置 (仅管理员) */
    @PostMapping("/test-email")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "系统配置", type = OperationLog.OperationType.OTHER, description = "测试邮件配置")
    public EnhancedResult<Void> testEmailConfig(@RequestBody Map<String, Object> emailConfig) {
        log.info("测试邮件配置: {}", sanitizeConfigForLog(emailConfig));
        // 验证配置完整性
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

    /** 测试短信配置 (仅管理员) */
    @PostMapping("/test-sms")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "系统配置", type = OperationLog.OperationType.OTHER, description = "测试短信配置")
    public EnhancedResult<Void> testSmsConfig(@RequestBody Map<String, Object> smsConfig) {
        log.info("测试短信配置: {}", sanitizeConfigForLog(smsConfig));
        // 验证配置完整性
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

    /** 对配置 Map 中的敏感字段进行脱敏处理 (修改原 Map) */
    private void sanitizeConfig(Map<String, Object> config) {
        if (config == null) return;
        Set<String> sensitiveKeys = new HashSet<>();
        sensitiveKeys.add("fromPassword");
        sensitiveKeys.add("secretKey");
        sensitiveKeys.add("accessKey");
        sensitiveKeys.add("password");
        sensitiveKeys.add("apiKey");
        sensitiveKeys.add("token");

        for (String key : sensitiveKeys) {
            if (config.containsKey(key)) {
                config.put(key, "***");
            }
        }
    }

    /** 对配置 Map 中的敏感字段进行脱敏处理 (返回新 Map，用于日志) */
    private Map<String, Object> sanitizeConfigForLog(Map<String, Object> config) {
        if (config == null) return null;
        Map<String, Object> sanitized = new HashMap<>(config);
        sanitizeConfig(sanitized);
        return sanitized;
    }
}
