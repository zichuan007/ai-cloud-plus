package com.ai.cloud.common.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/** JWT配置类 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** JWT密钥 */
    private String secret = "ai-cloud-plus-secret-key";

    /** 过期时间（毫秒）, 默认2小时 */
    private Long expiration = 7200000L; // 2小时

    /** 刷新阈值（毫秒），当令牌剩余时间少于该值时可刷新，默认30分钟 */
    private Long refreshThreshold = 1800000L; // 30分钟

    /** 刷新令牌有效期（毫秒），默认7天 */
    private Long refreshTokenExpiration = 604800000L; // 7天
}
