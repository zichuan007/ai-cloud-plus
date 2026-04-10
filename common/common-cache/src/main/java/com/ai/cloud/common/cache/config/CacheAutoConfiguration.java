package com.ai.cloud.common.cache.config;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.cache.lock.DistributedLock;

/**
 * 缓存自动配置类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
@AutoConfigureAfter(RedisAutoConfiguration.class)
@ConditionalOnClass(RedisTemplate.class)
@ConditionalOnBean(RedisTemplate.class)
public class CacheAutoConfiguration {

    private RedisTemplate<String, Object> redisTemplate;

    @Autowired(required = false)
    public void setRedisTemplate(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        if (redisTemplate != null) {
            RedisUtil.setRedisTemplate(redisTemplate);
            DistributedLock.setRedisTemplate(redisTemplate);
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public com.ai.cloud.common.cache.cache.CacheManager cacheManager() {
        return new com.ai.cloud.common.cache.cache.CacheManager();
    }
}
