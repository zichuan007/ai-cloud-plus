package com.ai.cloud.common.core.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import com.ai.cloud.common.core.aspect.MethodPerformanceAspect;
import com.ai.cloud.common.core.filter.TracingFilter;

import brave.Tracing;
import brave.http.HttpTracing;

/** 通用核心自动配置类 自动装配核心功能组件 */
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ConditionalOnClass(Tracing.class) // 只有在 Brave Tracing 存在时才激活
public class CoreAutoConfiguration {

    /** 自动配置追踪过滤器 */
    @Bean
    @ConditionalOnBean(HttpTracing.class)
    @ConditionalOnMissingBean
    public FilterRegistrationBean<TracingFilter> tracingFilter(HttpTracing httpTracing) {
        FilterRegistrationBean<TracingFilter> filterRegistrationBean =
                new FilterRegistrationBean<>(new TracingFilter(httpTracing));
        filterRegistrationBean.setUrlPatterns(java.util.Arrays.asList("/*"));
        filterRegistrationBean.setName("distributedTracingFilter");
        filterRegistrationBean.setOrder(2); // 设置适当顺序
        return filterRegistrationBean;
    }

    /** 自动配置性能监控切面 */
    @Bean
    @ConditionalOnMissingBean
    public MethodPerformanceAspect methodPerformanceAspect(Tracing tracing) {
        return new MethodPerformanceAspect();
    }

    /** 配置追踪相关组件 */
    @Bean
    @ConditionalOnMissingBean
    public TraceConfig traceConfig() {
        return new TraceConfig();
    }
}
