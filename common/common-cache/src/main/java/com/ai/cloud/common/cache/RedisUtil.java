package com.ai.cloud.common.cache;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;

/**
 * Redis 工具类 封装常用 Redis 操作，简化业务代码
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public final class RedisUtil {

    private static RedisTemplate<String, Object> redisTemplate;

    public static void setRedisTemplate(RedisTemplate<String, Object> template) {
        redisTemplate = template;
    }

    public static RedisTemplate<String, Object> getRedisTemplate() {
        return redisTemplate;
    }

    // ==================== String 操作 ====================

    public static void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public static void set(String key, Object value, Duration timeout) {
        redisTemplate.opsForValue().set(key, value, timeout);
    }

    public static void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public static void setIfAbsent(String key, Object value, Duration timeout) {
        redisTemplate.opsForValue().setIfAbsent(key, value, timeout);
    }

    public static Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public static <T> T get(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? clazz.cast(value) : null;
    }

    public static Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    public static Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    public static Long delete(Collection<String> keys) {
        return redisTemplate.delete(keys);
    }

    public static Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    public static Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    public static Double increment(String key, double delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    public static Long decrement(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    public static Long decrement(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }

    // ==================== Hash 操作 ====================

    public static void hPut(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    public static void hPutAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    public static Object hGet(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    public static <T> T hGet(String key, String hashKey, Class<T> clazz) {
        Object value = redisTemplate.opsForHash().get(key, hashKey);
        return value != null ? clazz.cast(value) : null;
    }

    public static Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    public static List<Object> hMultiGet(String key, Collection<Object> hashKeys) {
        return redisTemplate.opsForHash().multiGet(key, hashKeys);
    }

    public static Long hDelete(String key, Object... hashKeys) {
        return redisTemplate.opsForHash().delete(key, hashKeys);
    }

    public static Boolean hHasKey(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    public static Long hSize(String key) {
        return redisTemplate.opsForHash().size(key);
    }

    public static Long hIncrement(String key, String hashKey, long delta) {
        return redisTemplate.opsForHash().increment(key, hashKey, delta);
    }

    // ==================== List 操作 ====================

    public static Long lPush(String key, Object value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }

    public static Long lPushAll(String key, Object... values) {
        return redisTemplate.opsForList().leftPushAll(key, values);
    }

    public static Long rPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    public static Long rPushAll(String key, Object... values) {
        return redisTemplate.opsForList().rightPushAll(key, values);
    }

    public static Object lPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    public static Object rPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }

    public static Object lIndex(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }

    public static Long lSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    public static List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    public static void lTrim(String key, long start, long end) {
        redisTemplate.opsForList().trim(key, start, end);
    }

    // ==================== Set 操作 ====================

    public static Long sAdd(String key, Object... values) {
        return redisTemplate.opsForSet().add(key, values);
    }

    public static Long sRemove(String key, Object... values) {
        return redisTemplate.opsForSet().remove(key, values);
    }

    public static Object sPop(String key) {
        return redisTemplate.opsForSet().pop(key);
    }

    public static Boolean sIsMember(String key, Object value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }

    public static Set<Object> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    public static Long sSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }

    // ==================== ZSet 操作 ====================

    public static Boolean zAdd(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    public static Long zRemove(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(key, values);
    }

    public static Long zSize(String key) {
        return redisTemplate.opsForZSet().size(key);
    }

    public static Set<Object> zRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    public static Set<Object> zReverseRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }

    public static Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }

    // ==================== 过期时间操作 ====================

    public static Boolean expire(String key, Duration timeout) {
        return redisTemplate.expire(key, timeout);
    }

    public static Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    public static Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    public static Long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }

    public static Boolean persist(String key) {
        return redisTemplate.persist(key);
    }

    // ==================== Key 模糊匹配 ====================

    public static Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    public static Long countKeys(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        return keys != null ? keys.size() : 0L;
    }
}
