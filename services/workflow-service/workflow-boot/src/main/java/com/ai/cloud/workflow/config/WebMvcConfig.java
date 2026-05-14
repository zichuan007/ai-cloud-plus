package com.ai.cloud.workflow.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ai.cloud.workflow.security.TaskSyncAuthInterceptor;

import lombok.RequiredArgsConstructor;

/**
 * Web MVC 配置类 注册自定义拦截器
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final TaskSyncAuthInterceptor taskSyncAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(taskSyncAuthInterceptor)
                .addPathPatterns("/api/unified/tasks/**")
                .excludePathPatterns("/api/unified/tasks/pending", "/api/unified/tasks/*/approve");
    }
}
