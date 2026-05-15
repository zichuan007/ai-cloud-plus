package com.ai.cloud.common.security.config;

import java.nio.charset.StandardCharsets;

import javax.annotation.PostConstruct;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * JWT 配置类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-19
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** JWT 密钥（必须配置，长度≥32 字符） */
    private String secret;

    /** Access Token 过期时间（秒） */
    private Long expire;

    /** Refresh Token 过期时间（秒） */
    private Long refreshExpire;

    /**
     * 获取 Access Token 过期时间（毫秒）
     *
     * @return 过期时间（毫秒）
     */
    public Long getExpirationInMillis() {
        return expire * 1000;
    }

    /**
     * 获取 Refresh Token 过期时间（毫秒）
     *
     * @return 过期时间（毫秒）
     */
    public Long getRefreshExpirationInMillis() {
        return refreshExpire * 1000;
    }

    @PostConstruct
    public void validate() {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 64) {
            throw new IllegalStateException(
                    "JWT Secret 未配置或长度不足（HS512 需≥64字节），请在 application.yml 中配置 jwt.secret");
        }
        if (expire == null || expire <= 0) {
            throw new IllegalStateException(
                    "JWT expire 未配置或无效，请在 application.yml 中配置 jwt.expire（单位：秒）");
        }
        if (refreshExpire == null || refreshExpire <= 0) {
            throw new IllegalStateException(
                    "JWT refreshExpire 未配置或无效，请在 application.yml 中配置 jwt.refreshExpire（单位：秒）");
        }
    }
}
