package com.ai.cloud.common.cache;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Redis 极简工具类 高级开发视角：只封装最痛点的操作（如带过期时间的 set 和 类型安全的 get）， 复杂操作（List/Set/Hash）建议直接使用
 * RedisTemplate，避免过度封装。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public final class RedisUtil {

    private static RedisTemplate<String, Object> redisTemplate;

    /** 全局 ObjectMapper，用于处理 JSON 反序列化 */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.registerModule(new JavaTimeModule());
        MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public static void setRedisTemplate(RedisTemplate<String, Object> template) {
        redisTemplate = template;
    }

    public static RedisTemplate<String, Object> getRedisTemplate() {
        return redisTemplate;
    }

    // ==================== 核心 String 操作 ====================

    /** 设置缓存 */
    public static void set(String key, Object value) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, value);
        }
    }

    /** 设置缓存并指定过期时间 */
    public static void set(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        }
    }

    /** 设置缓存并指定过期时间 (Duration) */
    public static void set(String key, Object value, Duration timeout) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, value, timeout);
        }
    }

    /** 获取缓存 (返回 Object) */
    public static Object get(String key) {
        if (redisTemplate == null) return null;
        return redisTemplate.opsForValue().get(key);
    }

    /** 获取缓存并转换为目标类型 (解决 LinkedHashMap 强转报错问题) */
    public static <T> T get(String key, Class<T> clazz) {
        if (redisTemplate == null) return null;
        Object value = redisTemplate.opsForValue().get(key);
        return convertValue(value, clazz);
    }

    /** 删除缓存 */
    public static Boolean delete(String key) {
        if (redisTemplate == null) return false;
        return redisTemplate.delete(key);
    }

    /** 判断 Key 是否存在 */
    public static Boolean hasKey(String key) {
        if (redisTemplate == null) return false;
        return redisTemplate.hasKey(key);
    }

    /** 设置过期时间 */
    public static Boolean expire(String key, long timeout, TimeUnit unit) {
        if (redisTemplate == null) return false;
        return redisTemplate.expire(key, timeout, unit);
    }

    /** 设置过期时间 (Duration) */
    public static Boolean expire(String key, Duration timeout) {
        if (redisTemplate == null) return false;
        return redisTemplate.expire(key, timeout);
    }

    /** 自增 (用于计数器等) */
    public static Long increment(String key) {
        if (redisTemplate == null) return 0L;
        return redisTemplate.opsForValue().increment(key);
    }

    /** 获取匹配的所有 Key (慎用，生产环境可能阻塞) */
    public static java.util.Set<String> keys(String pattern) {
        if (redisTemplate == null) return java.util.Collections.emptySet();
        return redisTemplate.keys(pattern);
    }

    /** 批量删除 */
    public static Long delete(java.util.Collection<String> keys) {
        if (redisTemplate == null) return 0L;
        return redisTemplate.delete(keys);
    }

    // ==================== 内部辅助方法 ====================

    /** 类型转换核心逻辑 兼容 Redis 反序列化产生的 LinkedHashMap */
    @SuppressWarnings("unchecked")
    private static <T> T convertValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 Map 的情况
        if (value instanceof Map) {
            try {
                return MAPPER.convertValue(value, clazz);
            } catch (Exception e) {
                throw new RuntimeException("Redis 值类型转换失败: " + clazz.getName(), e);
            }
        }
        throw new ClassCastException(
                "无法将 " + value.getClass().getName() + " 转换为 " + clazz.getName());
    }
}
