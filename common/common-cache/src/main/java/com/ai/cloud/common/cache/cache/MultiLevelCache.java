package com.ai.cloud.common.cache.cache;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * 多级缓存 本地缓存 (Caffeine) + 分布式缓存 (Redis)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class MultiLevelCache {

    private final Cache<String, Object> localCache;
    private final String cacheName;
    private final Duration localExpire;
    private final Duration remoteExpire;

    public MultiLevelCache(
            String cacheName, int localMaxSize, Duration localExpire, Duration remoteExpire) {
        this.cacheName = cacheName;
        this.localExpire = localExpire;
        this.remoteExpire = remoteExpire;
        this.localCache =
                Caffeine.newBuilder()
                        .maximumSize(localMaxSize)
                        .expireAfterWrite(localExpire.toMillis(), TimeUnit.MILLISECONDS)
                        .build();
    }

    /**
     * 获取缓存 (先查本地，再查远程)
     *
     * @param key 缓存 Key
     * @param loader 数据加载器 (缓存未命中时执行)
     * @return 缓存值
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Supplier<T> loader) {
        String fullKey = buildKey(key);

        Object localValue = localCache.getIfPresent(fullKey);
        if (localValue != null) {
            return (T) localValue;
        }

        Object remoteValue = com.ai.cloud.common.cache.RedisUtil.get(fullKey);
        if (remoteValue != null) {
            localCache.put(fullKey, remoteValue);
            return (T) remoteValue;
        }

        if (loader != null) {
            T value = loader.get();
            if (value != null) {
                put(key, value);
            }
            return value;
        }

        return null;
    }

    /**
     * 写入缓存 (同时写入本地和远程)
     *
     * @param key 缓存 Key
     * @param value 缓存值
     */
    public void put(String key, Object value) {
        String fullKey = buildKey(key);
        localCache.put(fullKey, value);
        com.ai.cloud.common.cache.RedisUtil.set(fullKey, value, remoteExpire);
    }

    /**
     * 写入缓存 (自定义过期时间)
     *
     * @param key 缓存 Key
     * @param value 缓存值
     * @param remoteTtl 远程缓存过期时间
     */
    public void put(String key, Object value, Duration remoteTtl) {
        String fullKey = buildKey(key);
        localCache.put(fullKey, value);
        com.ai.cloud.common.cache.RedisUtil.set(fullKey, value, remoteTtl);
    }

    /**
     * 删除缓存 (同时删除本地和远程)
     *
     * @param key 缓存 Key
     */
    public void evict(String key) {
        String fullKey = buildKey(key);
        localCache.invalidate(fullKey);
        com.ai.cloud.common.cache.RedisUtil.delete(fullKey);
    }

    /** 清空缓存 */
    public void clear() {
        String pattern = cacheName + ":*";
        java.util.Set<String> keys = com.ai.cloud.common.cache.RedisUtil.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            com.ai.cloud.common.cache.RedisUtil.delete(keys);
        }
        localCache.invalidateAll();
    }

    /** 仅刷新本地缓存 */
    public void refreshLocal() {
        localCache.invalidateAll();
    }

    /**
     * 获取本地缓存统计
     *
     * @return 统计信息
     */
    public String getLocalCacheStats() {
        return String.format(
                "LocalCache[%s] - Size: %d, HitRate: %.2f%%, Evictions: %d",
                cacheName,
                localCache.estimatedSize(),
                localCache.stats().hitRate() * 100,
                localCache.stats().evictionCount());
    }

    private String buildKey(String key) {
        return cacheName + ":" + key;
    }
}
