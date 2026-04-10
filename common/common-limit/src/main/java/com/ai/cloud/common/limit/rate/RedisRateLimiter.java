package com.ai.cloud.common.limit.rate;

import java.time.Duration;
import java.util.Collections;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * 分布式限流器 基于 Redis + Lua 脚本实现滑动窗口限流
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class RedisRateLimiter {

    private static final String LIMIT_SCRIPT =
            "local key = KEYS[1]\n"
                    + "local limit = tonumber(ARGV[1])\n"
                    + "local window = tonumber(ARGV[2])\n"
                    + "local current = redis.call('time')[1]\n"
                    + "local clearBefore = current - window\n"
                    + "redis.call('zremrangebyscore', key, 0, clearBefore)\n"
                    + "local count = redis.call('zcard', key)\n"
                    + "if count < limit then\n"
                    + "    redis.call('zadd', key, current, current .. '-' .. math.random())\n"
                    + "    redis.call('expire', key, window)\n"
                    + "    return 1\n"
                    + "else\n"
                    + "    return 0\n"
                    + "end";

    private final RedisTemplate<String, Object> redisTemplate;
    private final DefaultRedisScript<Long> redisScript;

    public RedisRateLimiter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.redisScript = new DefaultRedisScript<>(LIMIT_SCRIPT, Long.class);
    }

    /**
     * 尝试获取许可
     *
     * @param key 限流 Key
     * @param limit 最大请求数
     * @param window 时间窗口
     * @return 是否允许
     */
    public boolean tryAcquire(String key, int limit, Duration window) {
        Long result =
                redisTemplate.execute(
                        redisScript,
                        Collections.singletonList(key),
                        String.valueOf(limit),
                        String.valueOf(window.getSeconds()));
        return result != null && result == 1L;
    }

    /**
     * 获取当前请求次数
     *
     * @param key 限流 Key
     * @return 当前次数
     */
    public long getCurrentCount(String key) {
        Object count = redisTemplate.opsForZSet().zCard(key);
        return count != null ? (Long) count : 0L;
    }

    /**
     * 重置限流计数
     *
     * @param key 限流 Key
     */
    public void reset(String key) {
        redisTemplate.delete(key);
    }
}
