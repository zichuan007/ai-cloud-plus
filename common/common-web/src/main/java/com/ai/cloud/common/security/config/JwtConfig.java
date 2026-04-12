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
    private String secret =
            "022bdc63c3c5a45879ee6581508b9d03adfec4a4658c0ab3d722e50c91a351c42c231cf43bb8f86998202bd301ec52239a74fc0c9a9aeccce604743367c9646b";

    /** 过期时间（秒）, 默认2小时 */
    private Long expire = 7200L; // 2小时

    /** 过期时间（毫秒）, 默认2小时（兼容旧配置） */
    private Long expiration = 7200000L; // 2小时

    /** 刷新阈值（毫秒），当令牌剩余时间少于该值时可刷新，默认30分钟 */
    private Long refreshThreshold = 1800000L; // 30分钟

    /** 刷新令牌有效期（毫秒），默认7天 */
    private Long refreshTokenExpiration = 604800000L; // 7天

    /**
     * 获取过期时间（毫秒） 优先使用 expiration，如果未设置则使用 expire * 1000
     *
     * @return 过期时间（毫秒）
     */
    public Long getExpirationInMillis() {
        if (expiration != null && expiration > 10000) {
            return expiration;
        }
        if (expire != null) {
            return expire * 1000;
        }
        return 7200000L;
    }
}
