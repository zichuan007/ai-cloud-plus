package com.ai.cloud.gateway.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * 网关安全配置属性 从 application.yml 读取网关鉴权相关配置，支持动态刷新
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "gateway.security")
public class GatewaySecurityProperties {

    /** 白名单路径（无需鉴权） */
    private List<String> whiteList;

    /** 透传 Header 配置 */
    private Headers headers = new Headers();

    /** 签名密钥 */
    private String signSecret;

    /** 签名有效期（毫秒） */
    private long signatureMaxAgeMs = 5000;

    @Data
    public static class Headers {
        private String userId = "X-User-Id";
        private String username = "X-Username";
        private String deptId = "X-Dept-Id";
        private String isAdmin = "X-Is-Admin";
        private String dataScope = "X-Data-Scope";
        private String roles = "X-Roles";
        private String traceId = "X-Trace-Id";
        private String authorization = "Authorization";
        private String signature = "X-Gateway-Signature";
        private String timestamp = "X-Gateway-Timestamp";
    }
}
