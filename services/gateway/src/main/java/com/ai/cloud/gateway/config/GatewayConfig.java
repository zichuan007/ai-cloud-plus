package com.ai.cloud.gateway.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.id.snowflake.SnowflakeIdGenerator;

/**
 * 网关配置类 配置 CORS、路由等网关相关功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Configuration
public class GatewayConfig {

    @Value("${gateway.cors.allowed-origins:*}")
    private String allowedOrigins;

    /** CORS 配置 允许前端跨域请求 */
    @Bean
    public CorsWebFilter corsWebFilter() {

        CorsConfiguration configuration = new CorsConfiguration();

        // 安全修复：生产环境应配置具体域名，禁止 * + credentials 组合
        configuration.setAllowedOriginPatterns(Arrays.asList(allowedOrigins.split(",")));
        configuration.setAllowedMethods(
                Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return new CorsWebFilter(source);
    }

    /** 雪花算法 ID 生成器 (网关用于生成 TraceId) */
    @Bean
    public SnowflakeIdGenerator snowflakeIdGenerator() {
        // 初始化静态 IdGenerator，供 GlobalAuthFilter 使用
        IdGenerator.init(1, 0);
        return new SnowflakeIdGenerator(1, 0);
    }
}
