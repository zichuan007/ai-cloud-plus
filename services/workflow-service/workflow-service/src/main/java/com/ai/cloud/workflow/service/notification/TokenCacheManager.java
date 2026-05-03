package com.ai.cloud.workflow.service.notification;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Token 缓存管理器。 用于缓存第三方平台的 Access Token，避免频繁请求导致频率限制。 支持自动过期检查和刷新。
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-20
 */
@Slf4j
@Component
public class TokenCacheManager {

    /** Token 缓存存储 */
    private final ConcurrentHashMap<String, CachedToken> tokenCache = new ConcurrentHashMap<>();

    /** Token 默认有效期（秒），提前 5 分钟刷新 */
    private static final long DEFAULT_EXPIRE_SECONDS = 7200;

    private static final long REFRESH_AHEAD_SECONDS = 300;

    /**
     * 获取缓存的 Token。 如果 Token 不存在或已过期，返回 null。
     *
     * @param cacheKey 缓存键
     * @return 有效的 Token，如果不存在或已过期则返回 null
     */
    public String getToken(String cacheKey) {
        CachedToken cached = tokenCache.get(cacheKey);
        if (cached == null) {
            return null;
        }

        if (cached.isExpired()) {
            tokenCache.remove(cacheKey);
            log.debug("Token 已过期，已移除: cacheKey={}", cacheKey);
            return null;
        }

        return cached.getToken();
    }

    /**
     * 缓存 Token。
     *
     * @param cacheKey 缓存键
     * @param token Token 值
     * @param expiresIn 有效期（秒）
     */
    public void putToken(String cacheKey, String token, long expiresIn) {
        CachedToken cachedToken = new CachedToken(token, expiresIn);
        tokenCache.put(cacheKey, cachedToken);
        log.debug("Token 已缓存: cacheKey={}, expiresIn={}s", cacheKey, expiresIn);
    }

    /**
     * 缓存 Token（使用默认有效期）。
     *
     * @param cacheKey 缓存键
     * @param token Token 值
     */
    public void putToken(String cacheKey, String token) {
        putToken(cacheKey, token, DEFAULT_EXPIRE_SECONDS);
    }

    /**
     * 移除缓存的 Token。
     *
     * @param cacheKey 缓存键
     */
    public void removeToken(String cacheKey) {
        tokenCache.remove(cacheKey);
        log.debug("Token 已手动移除: cacheKey={}", cacheKey);
    }

    /**
     * 检查 Token 是否需要刷新（已过期或即将过期）。
     *
     * @param cacheKey 缓存键
     * @return 如果需要刷新返回 true，否则返回 false
     */
    public boolean needsRefresh(String cacheKey) {
        CachedToken cached = tokenCache.get(cacheKey);
        if (cached == null) {
            return true;
        }
        return cached.isExpired() || cached.isAboutToExpire(REFRESH_AHEAD_SECONDS);
    }

    /** 清空所有缓存。 */
    public void clear() {
        tokenCache.clear();
        log.info("所有 Token 缓存已清空");
    }

    /**
     * 获取缓存大小。
     *
     * @return 缓存的 Token 数量
     */
    public int size() {
        return tokenCache.size();
    }

    /** 缓存的 Token 实体。 */
    private static class CachedToken {
        private final String token;
        private final long expireTime;

        CachedToken(String token, long expiresIn) {
            this.token = token;
            this.expireTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expiresIn);
        }

        String getToken() {
            return token;
        }

        boolean isExpired() {
            return System.currentTimeMillis() >= expireTime;
        }

        boolean isAboutToExpire(long aheadSeconds) {
            return System.currentTimeMillis()
                    >= (expireTime - TimeUnit.SECONDS.toMillis(aheadSeconds));
        }
    }
}
