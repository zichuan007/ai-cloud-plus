package com.ai.cloud.common.security.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ai.cloud.common.security.interceptor.ApiSignatureInterceptor;

import lombok.RequiredArgsConstructor;

/**
 * Web MVC 配置
 * 注册签名验证拦截器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final ApiSignatureInterceptor apiSignatureInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(apiSignatureInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/register"); // 登录注册通常不需要签名
    }
}
