package com.ai.cloud.common.limit.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

import com.ai.cloud.common.limit.aspect.LimitAspect;

/**
 * 限流自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
@ConditionalOnClass(RedisTemplate.class)
@ConditionalOnBean(RedisTemplate.class)
public class LimitAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LimitAspect limitAspect(RedisTemplate<String, Object> redisTemplate) {
        return new LimitAspect(redisTemplate);
    }
}
