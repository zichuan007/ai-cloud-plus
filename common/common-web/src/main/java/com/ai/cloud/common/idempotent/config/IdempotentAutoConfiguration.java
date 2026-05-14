package com.ai.cloud.common.idempotent.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.idempotent.interceptor.IdempotentInterceptor;

/**
 * 幂等性自动配置，仅注册 Bean，拦截器由业务服务按需注册到 WebMvcConfigurer
 *
 * @author libin
 * @version V1.1
 * @since 2026-04-12
 */
@Configuration
public class IdempotentAutoConfiguration {

    @Bean
    @ConditionalOnBean({StringRedisTemplate.class, ObjectMapper.class})
    public IdempotentInterceptor idempotentInterceptor(
            StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        return new IdempotentInterceptor(redisTemplate, objectMapper);
    }
}
