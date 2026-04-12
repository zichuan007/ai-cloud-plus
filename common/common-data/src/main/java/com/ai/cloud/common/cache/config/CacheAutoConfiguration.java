package com.ai.cloud.common.cache.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.cache.lock.DistributedLock;

/**
 * Redis 缓存配置类 覆盖默认的 RedisTemplate，使用 JSON 序列化器，并初始化静态工具类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
public class CacheAutoConfiguration {

    /** 创建 RedisTemplate<String, Object> Bean，使用 JSON 序列化器 */
    @Bean
    @Primary
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Key 使用 String 序列化
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Value 使用 JSON 序列化
        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();

        // 初始化静态工具类
        RedisUtil.setRedisTemplate(template);
        DistributedLock.setRedisTemplate(template);

        return template;
    }
}
