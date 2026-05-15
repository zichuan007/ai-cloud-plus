package com.ai.cloud.common.security.config;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ai.cloud.common.security.interceptor.PermissionInterceptor;
import com.ai.cloud.common.security.permission.PermissionRegistry;

/**
 * 权限拦截器自动注册配置 仅在 Servlet 环境生效（网关为 WebFlux，不加载）
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebMvcPermissionConfig implements WebMvcConfigurer {

    @Value("${security.permit-all-patterns:/actuator/**}")
    private String[] permitAllPatterns;

    @Autowired(required = false)
    private List<PermissionRegistry> registries;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        PermissionInterceptor interceptor =
                new PermissionInterceptor(
                        registries != null ? registries : Collections.emptyList());
        registry.addInterceptor(interceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(permitAllPatterns);
    }
}
