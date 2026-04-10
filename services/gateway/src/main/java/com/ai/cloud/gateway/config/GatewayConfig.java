package com.ai.cloud.gateway.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.ai.cloud.common.id.snowflake.SnowflakeIdGenerator;

/**
 * 网关配置类 配置 CORS、限流、路由等网关相关功能 (已集成新通用组件)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Configuration
@EnableWebFluxSecurity
public class GatewayConfig {

    /** 安全配置 - 禁用 CSRF，网关只做路由转发 */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges.anyExchange().permitAll())
                .build();
    }

    /** CORS 配置 允许前端跨域请求 */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(
                Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /** 雪花算法 ID 生成器 (网关用于生成 TraceId) */
    @Bean
    public SnowflakeIdGenerator snowflakeIdGenerator() {
        // 初始化静态 IdGenerator，供 GlobalRateLimitFilter 使用
        com.ai.cloud.common.id.snowflake.IdGenerator.init(1, 0);
        return new SnowflakeIdGenerator(1, 0);
    }
}
