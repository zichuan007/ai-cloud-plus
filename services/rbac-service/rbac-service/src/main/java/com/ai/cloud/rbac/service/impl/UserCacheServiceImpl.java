package com.ai.cloud.rbac.service.impl;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ai.cloud.common.cache.bloom.BloomFilterUtil;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.UserCacheService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户缓存服务实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class UserCacheServiceImpl implements UserCacheService {

    private final StringRedisTemplate redisTemplate;
    private final BloomFilterUtil bloomFilterUtil;
    private final ObjectMapper objectMapper;

    @Override
    public User getUser(String username, Supplier<User> dbLoader) {
        String cacheKey = CacheConstants.USER_INFO_KEY + username;

        // 1. 查缓存
        try {
            String cachedJson = redisTemplate.opsForValue().get(cacheKey);
            if (cachedJson != null) {
                if ("NULL".equals(cachedJson)) {
                    return null;
                }
                return objectMapper.readValue(cachedJson, User.class);
            }
        } catch (Exception e) {
            log.warn("Redis 缓存读取失败: {}", e.getMessage());
        }

        // 2. 查布隆过滤器
        if (!bloomFilterUtil.mightContain(CacheConstants.USER_BLOOM_FILTER, username, 100000)) {
            log.debug("布隆过滤器拦截: username={}", username);
            return null;
        }

        // 3. 缓存未命中且布隆过滤器通过，调用 Loader 查 DB
        User user = dbLoader.get();

        // 4. 回填缓存和布隆过滤器
        try {
            if (user != null) {
                redisTemplate
                        .opsForValue()
                        .set(cacheKey, objectMapper.writeValueAsString(user), 2, TimeUnit.HOURS);
                bloomFilterUtil.add(CacheConstants.USER_BLOOM_FILTER, username, 100000);
            } else {
                redisTemplate.opsForValue().set(cacheKey, "NULL", 5, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            log.warn("Redis 缓存写入失败: {}", e.getMessage());
        }

        return user;
    }

    @Override
    public void putUserCache(User user) {
        if (user == null) {
            return;
        }
        try {
            String cacheKey = CacheConstants.USER_INFO_KEY + user.getUsername();
            redisTemplate
                    .opsForValue()
                    .set(cacheKey, objectMapper.writeValueAsString(user), 2, TimeUnit.HOURS);
            bloomFilterUtil.add(CacheConstants.USER_BLOOM_FILTER, user.getUsername(), 100000);
        } catch (Exception e) {
            log.warn("写入用户缓存失败: {}", e.getMessage());
        }
    }

    @Override
    public void putNullUserCache(String username) {
        try {
            String cacheKey = CacheConstants.USER_INFO_KEY + username;
            redisTemplate.opsForValue().set(cacheKey, "NULL", 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("写入空值缓存失败: {}", e.getMessage());
        }
    }

    @Override
    public void addToBloomFilter(String username) {
        try {
            bloomFilterUtil.add(CacheConstants.USER_BLOOM_FILTER, username, 100000);
        } catch (Exception e) {
            log.warn("加入布隆过滤器失败: {}", e.getMessage());
        }
    }

    @Override
    public void evictUserCache(String username) {
        try {
            String cacheKey = CacheConstants.USER_INFO_KEY + username;
            redisTemplate.delete(cacheKey);
        } catch (Exception e) {
            log.warn("清除用户缓存失败: {}", e.getMessage());
        }
    }
}
