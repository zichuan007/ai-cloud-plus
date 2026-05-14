package com.ai.cloud.rbac.service;

import java.util.function.Supplier;

import com.ai.cloud.rbac.dao.entity.User;

/**
 * 用户缓存服务接口 负责处理 Redis 缓存和布隆过滤器逻辑，实现与业务逻辑解耦
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
public interface UserCacheService {

    /**
     * 获取用户（带缓存和布隆过滤器防御）
     *
     * @param username 用户名
     * @param dbLoader 数据库加载器（当缓存未命中时调用）
     * @return 用户对象或 null
     */
    User getUser(String username, Supplier<User> dbLoader);

    /**
     * 将用户放入缓存
     *
     * @param user 用户对象
     */
    void putUserCache(User user);

    /**
     * 缓存空值（防止缓存穿透）
     *
     * @param username 用户名
     */
    void putNullUserCache(String username);

    /**
     * 将用户名加入布隆过滤器
     *
     * @param username 用户名
     */
    void addToBloomFilter(String username);

    /**
     * 清除用户缓存
     *
     * @param username 用户名
     */
    void evictUserCache(String username);
}
