package com.ai.cloud.rbac.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ai.cloud.rbac.interceptor.AuthLogInterceptor;

/** Web MVC配置类 */
@Configuration
@lombok.RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthLogInterceptor authLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册认证日志拦截器
        registry.addInterceptor(authLogInterceptor)
                .addPathPatterns("/**") // 拦截所有请求
                .excludePathPatterns(
                        "/auth/login", "/auth/register", "/auth/refresh", "/auth/logout");
    }
}
