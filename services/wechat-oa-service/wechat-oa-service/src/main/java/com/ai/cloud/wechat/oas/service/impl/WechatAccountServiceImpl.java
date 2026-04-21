package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.dao.entity.WechatAccount;
import com.ai.cloud.wechat.oas.dao.mapper.WechatAccountMapper;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 微信公众号账号 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatAccountServiceImpl extends ServiceImpl<WechatAccountMapper, WechatAccount>
        implements IWechatAccountService {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedissonClient redissonClient;
    private final WechatApiClient wechatApiClient;

    @Override
    public boolean refreshAccessToken(Long accountId) {
        WechatAccount account = getById(accountId);
        if (account == null) {
            log.warn("公众号不存在, accountId={}", accountId);
            return false;
        }

        // 校验 appId 和 appSecret 是否已配置
        if (account.getAppId() == null
                || account.getAppId().isEmpty()
                || account.getAppSecret() == null
                || account.getAppSecret().isEmpty()) {
            log.error("公众号 AppID 或 AppSecret 未配置, accountId={}", accountId);
            return false;
        }

        try {
            // 调用微信 API 获取 access_token (使用账号独立的 appId/appSecret)
            String token =
                    wechatApiClient.getAccessToken(account.getAppId(), account.getAppSecret());
            if (token == null || token.isEmpty()) {
                log.error("调用微信 API 获取 access_token 失败, accountId={}", accountId);
                return false;
            }

            LocalDateTime expireTime = LocalDateTime.now().plusSeconds(7200);

            // 更新数据库
            account.setAccessToken(token);
            account.setTokenExpireTime(expireTime);
            updateById(account);

            // 写入 Redis 缓存
            String redisKey = WechatOaConstants.RedisKey.ACCESS_TOKEN + accountId;
            stringRedisTemplate
                    .opsForValue()
                    .set(redisKey, token, 7000, java.util.concurrent.TimeUnit.SECONDS);

            log.info("刷新 access_token 成功, accountId={}", accountId);
            return true;
        } catch (Exception e) {
            log.error("刷新 access_token 失败, accountId={}", accountId, e);
            return false;
        }
    }

    @Override
    public String getValidAccessToken(Long accountId) {
        // 1. 优先从 Redis 获取
        String redisKey = WechatOaConstants.RedisKey.ACCESS_TOKEN + accountId;
        String token = stringRedisTemplate.opsForValue().get(redisKey);

        if (token != null) {
            return token;
        }

        // 2. Redis 没有，尝试获取分布式锁进行刷新
        String lockKey = "wechat:token:refresh:lock:" + accountId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试获取锁，等待 1 秒，锁过期时间 10 秒
            if (lock.tryLock(1, 10, TimeUnit.SECONDS)) {
                try {
                    // 双重检查：获取锁后再次检查 Redis，防止其他线程已经刷新
                    token = stringRedisTemplate.opsForValue().get(redisKey);
                    if (token != null) {
                        return token;
                    }

                    // 检查数据库是否过期
                    WechatAccount account = getById(accountId);
                    if (account != null
                            && account.getAccessToken() != null
                            && account.getTokenExpireTime() != null
                            && account.getTokenExpireTime().isAfter(LocalDateTime.now())) {

                        token = account.getAccessToken();
                        long seconds =
                                java.time.Duration.between(
                                                LocalDateTime.now(), account.getTokenExpireTime())
                                        .getSeconds();
                        stringRedisTemplate
                                .opsForValue()
                                .set(
                                        redisKey,
                                        token,
                                        seconds,
                                        java.util.concurrent.TimeUnit.SECONDS);
                        return token;
                    }

                    // 确实过期了，执行刷新
                    refreshAccessToken(accountId);
                    return stringRedisTemplate.opsForValue().get(redisKey);

                } finally {
                    lock.unlock();
                }
            } else {
                // 获取锁失败，说明有其他线程正在刷新，等待一下再试
                Thread.sleep(500);
                return stringRedisTemplate.opsForValue().get(redisKey);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取 Token 刷新锁被中断", e);
            return null;
        }
    }
}
