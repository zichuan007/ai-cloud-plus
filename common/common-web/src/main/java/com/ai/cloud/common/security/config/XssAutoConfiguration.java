package com.ai.cloud.common.security.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.security.xss.XssFilter;

/**
 * XSS 防护自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
public class XssAutoConfiguration {

    @Bean
    public FilterRegistrationBean<XssFilter> xssFilterRegistration() {
        FilterRegistrationBean<XssFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new XssFilter());
        registration.addUrlPatterns("/*");
        registration.setName("xssFilter");
        registration.setOrder(1); // 在 Security 过滤器之前执行
        return registration;
    }
}
