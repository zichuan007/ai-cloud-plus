package com.ai.cloud.workflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * 飞书配置属性类。 用于从 application.yml 中读取飞书相关配置。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@Data
@Component
@ConfigurationProperties(prefix = "feishu")
public class FeishuProperties {

    /** 飞书应用 App ID */
    private String appId;

    /** 飞书应用 App Secret */
    private String appSecret;

    /** 是否启用飞书通知 */
    private Boolean enabled = true;
}
