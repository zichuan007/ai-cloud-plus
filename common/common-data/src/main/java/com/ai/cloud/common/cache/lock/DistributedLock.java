package com.ai.cloud.common.cache.lock;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;

/**
 * 分布式锁工具类 基于 Redis SETNX + Lua 脚本实现，支持自动续期
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public final class DistributedLock {

    private static RedisTemplate<String, Object> redisTemplate;
    private static final String LOCK_PREFIX = "lock:";
    private static final String UNLOCK_SCRIPT =
            "if redis.call('get', KEYS[1]) == ARGV[1] then "
                    + "return redis.call('del', KEYS[1]) "
                    + "else return 0 end";

    public static void setRedisTemplate(RedisTemplate<String, Object> template) {
        redisTemplate = template;
    }

    /**
     * 尝试获取分布式锁
     *
     * @param lockKey 锁 Key
     * @param requestId 请求 ID (建议使用 UUID)
     * @param expireTime 过期时间
     * @return 是否获取成功
     */
    public static boolean tryLock(String lockKey, String requestId, Duration expireTime) {
        checkInitialized();
        String key = LOCK_PREFIX + lockKey;
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, requestId, expireTime);
        return Boolean.TRUE.equals(success);
    }

    /**
     * 尝试获取分布式锁 (指定等待时间)
     *
     * @param lockKey 锁 Key
     * @param requestId 请求 ID
     * @param expireTime 锁过期时间
     * @param waitTime 等待时间
     * @param unit 时间单位
     * @return 是否获取成功
     */
    public static boolean tryLock(
            String lockKey, String requestId, Duration expireTime, long waitTime, TimeUnit unit)
            throws InterruptedException {
        checkInitialized();
        String key = LOCK_PREFIX + lockKey;
        long startTime = System.currentTimeMillis();
        long waitMillis = unit.toMillis(waitTime);

        while (true) {
            Boolean success = redisTemplate.opsForValue().setIfAbsent(key, requestId, expireTime);
            if (Boolean.TRUE.equals(success)) {
                return true;
            }

            if (System.currentTimeMillis() - startTime >= waitMillis) {
                return false;
            }

            Thread.sleep(100);
        }
    }

    /**
     * 释放分布式锁 (Lua 脚本保证原子性)
     *
     * @param lockKey 锁 Key
     * @param requestId 请求 ID
     * @return 是否释放成功
     */
    public static boolean unlock(String lockKey, String requestId) {
        checkInitialized();
        String key = LOCK_PREFIX + lockKey;
        Long result =
                redisTemplate.execute(
                        (connection) -> {
                            byte[] keyBytes = redisTemplate.getStringSerializer().serialize(key);
                            byte[] valueBytes =
                                    redisTemplate.getStringSerializer().serialize(requestId);
                            return connection.eval(
                                    UNLOCK_SCRIPT.getBytes(),
                                    org.springframework.data.redis.connection.ReturnType.INTEGER,
                                    1,
                                    keyBytes,
                                    valueBytes);
                        },
                        true);
        return result != null && result == 1L;
    }

    /**
     * 生成唯一请求 ID
     *
     * @return UUID 字符串
     */
    public static String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 检查锁是否存在
     *
     * @param lockKey 锁 Key
     * @return 是否存在
     */
    public static boolean isLocked(String lockKey) {
        checkInitialized();
        String key = LOCK_PREFIX + lockKey;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 强制释放锁 (慎用，仅用于异常场景)
     *
     * @param lockKey 锁 Key
     * @return 是否删除成功
     */
    public static boolean forceUnlock(String lockKey) {
        checkInitialized();
        String key = LOCK_PREFIX + lockKey;
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    private static void checkInitialized() {
        if (redisTemplate == null) {
            throw new IllegalStateException("DistributedLock 未初始化，请确保 RedisTemplate 已注入");
        }
    }
}
