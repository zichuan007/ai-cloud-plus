package com.ai.cloud.gateway.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * 网关配置类 配置 CORS、限流、路由等网关相关功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Configuration
public class GatewayConfig {

    /** CORS 配置 允许前端跨域请求 */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 生产环境应具体指定域名，这里为了开发方便使用通配符
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(
                Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true); // 允许携带认证信息
        configuration.setMaxAge(3600L); // 预检请求缓存时间

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /** 自定义路由定位器配置（如果需要） */
    // @Bean
    // public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
    //     return builder.routes()
    //         .route("rbac-service", r -> r.path("/auth/**", "/api/users/**")
    //             .filters(f -> f.stripPrefix(1))
    //             .uri("lb://rbac-service"))
    //         .build();
    // }
}
