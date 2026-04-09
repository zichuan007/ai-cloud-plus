package com.ai.cloud.common.core.config;

import javax.annotation.Resource;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import com.ai.cloud.common.core.filter.TraceIdFilter;

/** 通用配置类. 配置通用组件和功能 */
@Configuration
public class CommonConfig {

    @Resource private TraceIdFilter traceIdFilter;

    /**
     * 注册TraceId过滤器. 用于为每个请求分配唯一的追踪ID
     *
     * @return 过滤器注册Bean
     */
    @Bean
    public FilterRegistrationBean<TraceIdFilter> traceIdFilterRegistration() {
        FilterRegistrationBean<TraceIdFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(traceIdFilter);
        registration.addUrlPatterns("/*");
        registration.setName("traceIdFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE); // 最高优先级，最先执行
        return registration;
    }
}
