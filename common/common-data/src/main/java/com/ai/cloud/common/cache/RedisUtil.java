package com.ai.cloud.common.cache;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Redis 工具类 封装常用 Redis 操作，简化业务代码
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public final class RedisUtil {

    private static RedisTemplate<String, Object> redisTemplate;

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

    // ==================== String 操作 ====================

    public static void set(String key, Object value) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForValue().set(key, value);
    }

    public static void set(String key, Object value, Duration timeout) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForValue().set(key, value, timeout);
    }

    public static void set(String key, Object value, long timeout, TimeUnit unit) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public static void setIfAbsent(String key, Object value, Duration timeout) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForValue().setIfAbsent(key, value, timeout);
    }

    public static Object get(String key) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForValue().get(key);
    }

    public static <T> T get(String key, Class<T> clazz) {
        if (redisTemplate == null) return null;
        Object value = redisTemplate.opsForValue().get(key);
        return convertRedisValue(value, clazz);
    }

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    /**
     * 将 Redis 读取的值转换为目标类型 兼容直接匹配和 LinkedHashMap 转换
     */
    @SuppressWarnings("unchecked")
    private static <T> T convertRedisValue(Object value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        // 1. 类型直接匹配
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        // 2. 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

        // 兼容 JSON 反序列化为 LinkedHashMap 的情况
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

    public static Boolean hasKey(String key) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.hasKey(key);
    }

    public static Boolean delete(String key) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.delete(key);
    }

    public static Long delete(Collection<String> keys) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.delete(keys);
    }

    public static Long increment(String key, long delta) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForValue().increment(key, delta);
    }

    public static Long increment(String key) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForValue().increment(key);
    }

    public static Double increment(String key, double delta) {

        if (redisTemplate == null) {
            return 0.0;
        }
        return redisTemplate.opsForValue().increment(key, delta);
    }

    public static Long decrement(String key, long delta) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    public static Long decrement(String key) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForValue().decrement(key);
    }

    // ==================== Hash 操作 ====================

    public static void hPut(String key, String hashKey, Object value) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    public static void hPutAll(String key, Map<String, Object> map) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForHash().putAll(key, map);
    }

    public static Object hGet(String key, String hashKey) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    public static <T> T hGet(String key, String hashKey, Class<T> clazz) {
        if (redisTemplate == null) return null;
        Object value = redisTemplate.opsForHash().get(key, hashKey);
        if (value == null) return null;

        if (clazz.isInstance(value)) {
            return clazz.cast(value);
        }

        // 兼容 JSON 反序列化为 LinkedHashMap 的情况
        if (value instanceof Map) {
            try {
                return MAPPER.convertValue(value, clazz);
            } catch (Exception e) {
                throw new RuntimeException("Redis Hash 值类型转换失败: " + clazz.getName(), e);
            }
        }

        throw new ClassCastException(
                "无法将 " + value.getClass().getName() + " 转换为 " + clazz.getName());
    }

    public static Map<Object, Object> hGetAll(String key) {

        if (redisTemplate == null) {
            return Map.of();
        }
        return redisTemplate.opsForHash().entries(key);
    }

    public static List<Object> hMultiGet(String key, Collection<Object> hashKeys) {

        if (redisTemplate == null) {
            return List.of();
        }
        return redisTemplate.opsForHash().multiGet(key, hashKeys);
    }

    public static Long hDelete(String key, Object... hashKeys) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForHash().delete(key, hashKeys);
    }

    public static Boolean hHasKey(String key, String hashKey) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    public static Long hSize(String key) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForHash().size(key);
    }

    public static Long hIncrement(String key, String hashKey, long delta) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForHash().increment(key, hashKey, delta);
    }

    // ==================== List 操作 ====================

    public static Long lPush(String key, Object value) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForList().leftPush(key, value);
    }

    public static Long lPushAll(String key, Object... values) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForList().leftPushAll(key, values);
    }

    public static Long rPush(String key, Object value) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForList().rightPush(key, value);
    }

    public static Long rPushAll(String key, Object... values) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForList().rightPushAll(key, values);
    }

    public static Object lPop(String key) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForList().leftPop(key);
    }

    public static Object rPop(String key) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForList().rightPop(key);
    }

    public static Object lIndex(String key, long index) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForList().index(key, index);
    }

    public static Long lSize(String key) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForList().size(key);
    }

    public static List<Object> lRange(String key, long start, long end) {

        if (redisTemplate == null) {
            return List.of();
        }
        return redisTemplate.opsForList().range(key, start, end);
    }

    public static void lTrim(String key, long start, long end) {

        if (redisTemplate == null) {
            return;
        }
        redisTemplate.opsForList().trim(key, start, end);
    }

    public static Long sAdd(String key, Object... values) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForSet().add(key, values);
    }

    public static Long sRemove(String key, Object... values) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForSet().remove(key, values);
    }

    public static Object sPop(String key) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForSet().pop(key);
    }

    public static Boolean sIsMember(String key, Object value) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.opsForSet().isMember(key, value);
    }

    public static Set<Object> sMembers(String key) {

        if (redisTemplate == null) {
            return Set.of();
        }
        return redisTemplate.opsForSet().members(key);
    }

    public static Long sSize(String key) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForSet().size(key);
    }

    public static Boolean zAdd(String key, Object value, double score) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    public static Long zRemove(String key, Object... values) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForZSet().remove(key, values);
    }

    public static Long zSize(String key) {

        if (redisTemplate == null) {
            return 0L;
        }
        return redisTemplate.opsForZSet().size(key);
    }

    public static Set<Object> zRange(String key, long start, long end) {

        if (redisTemplate == null) {
            return Set.of();
        }
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    public static Set<Object> zReverseRange(String key, long start, long end) {

        if (redisTemplate == null) {
            return Set.of();
        }
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }

    public static Double zScore(String key, Object value) {

        if (redisTemplate == null) {
            return null;
        }
        return redisTemplate.opsForZSet().score(key, value);
    }

    public static Boolean expire(String key, Duration timeout) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.expire(key, timeout);
    }

    public static Boolean expire(String key, long timeout, TimeUnit unit) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.expire(key, timeout, unit);
    }

    public static Long getExpire(String key) {

        if (redisTemplate == null) {
            return -1L;
        }
        return redisTemplate.getExpire(key);
    }

    public static Long getExpire(String key, TimeUnit unit) {

        if (redisTemplate == null) {
            return -1L;
        }
        return redisTemplate.getExpire(key, unit);
    }

    public static Boolean persist(String key) {

        if (redisTemplate == null) {
            return false;
        }
        return redisTemplate.persist(key);
    }

    public static Set<String> keys(String pattern) {

        if (redisTemplate == null) {
            return Set.of();
        }
        return redisTemplate.keys(pattern);
    }

    public static Long countKeys(String pattern) {

        if (redisTemplate == null) {
            return 0L;
        }
        Set<String> keys = redisTemplate.keys(pattern);
        return keys != null ? keys.size() : 0L;
    }
}
