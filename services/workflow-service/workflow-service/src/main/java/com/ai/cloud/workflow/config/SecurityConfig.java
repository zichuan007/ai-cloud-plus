package com.ai.cloud.workflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 工作流服务安全配置。
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-20
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf()
                .disable() // 禁用 CSRF，适配前后端分离及微服务调用
                .authorizeRequests()
                // 放行健康检查等基础接口
                .antMatchers("/actuator/**")
                .permitAll()
                // 其他接口需要认证（走网关 JWT 校验）
                .anyRequest()
                .authenticated();

        return http.build();
    }
}
