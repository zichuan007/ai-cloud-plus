package com.ai.cloud.common.cache.cache;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 多级缓存管理器 统一管理多个缓存实例
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Component
public class CacheManager {

    private final Map<String, MultiLevelCache> cacheMap = new ConcurrentHashMap<>();

    @Value("${cache.local.max-size:1000}")
    private int defaultLocalMaxSize;

    @Value("${cache.local.expire:300000}")
    private long defaultLocalExpireMs;

    @Value("${cache.remote.expire:600000}")
    private long defaultRemoteExpireMs;

    /**
     * 获取或创建缓存实例
     *
     * @param cacheName 缓存名称
     * @return 缓存实例
     */
    public MultiLevelCache getCache(String cacheName) {
        return cacheMap.computeIfAbsent(cacheName, this::createDefaultCache);
    }

    /**
     * 获取或创建缓存实例 (自定义配置)
     *
     * @param cacheName 缓存名称
     * @param localMaxSize 本地缓存最大容量
     * @param localExpire 本地缓存过期时间
     * @param remoteExpire 远程缓存过期时间
     * @return 缓存实例
     */
    public MultiLevelCache getCache(
            String cacheName, int localMaxSize, Duration localExpire, Duration remoteExpire) {
        return cacheMap.computeIfAbsent(
                cacheName,
                name -> new MultiLevelCache(name, localMaxSize, localExpire, remoteExpire));
    }

    /**
     * 清空指定缓存
     *
     * @param cacheName 缓存名称
     */
    public void clearCache(String cacheName) {
        MultiLevelCache cache = cacheMap.get(cacheName);
        if (cache != null) {
            cache.clear();
        }
    }

    /** 清空所有缓存 */
    public void clearAll() {
        cacheMap.values().forEach(MultiLevelCache::clear);
    }

    /** 刷新所有本地缓存 */
    public void refreshAllLocal() {
        cacheMap.values().forEach(MultiLevelCache::refreshLocal);
    }

    /**
     * 获取缓存统计信息
     *
     * @return 统计信息 Map
     */
    public Map<String, String> getStats() {
        Map<String, String> stats = new java.util.HashMap<>();
        cacheMap.forEach((name, cache) -> stats.put(name, cache.getLocalCacheStats()));
        return stats;
    }

    private MultiLevelCache createDefaultCache(String name) {
        return new MultiLevelCache(
                name,
                defaultLocalMaxSize,
                Duration.ofMillis(defaultLocalExpireMs),
                Duration.ofMillis(defaultRemoteExpireMs));
    }
}
