package com.ai.cloud.common.idempotent.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.idempotent.interceptor.IdempotentInterceptor;

/**
 * 幂等性自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
public class IdempotentAutoConfiguration implements WebMvcConfigurer {

    @Bean
    @ConditionalOnBean({StringRedisTemplate.class, ObjectMapper.class})
    public IdempotentInterceptor idempotentInterceptor(
            StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        return new IdempotentInterceptor(redisTemplate, objectMapper);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注意：这里不自动注册，由业务服务按需注册
        // 业务服务需要在 WebMvcConfig 中手动添加：
        // registry.addInterceptor(idempotentInterceptor).addPathPatterns("/api/**");
    }
}
