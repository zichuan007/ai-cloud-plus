package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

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

    @Override
    public boolean refreshAccessToken(Long accountId) {
        WechatAccount account = getById(accountId);
        if (account == null) {
            log.warn("公众号不存在, accountId={}", accountId);
            return false;
        }

        try {
            // TODO: 调用微信 API 获取 access_token
            // 这里先模拟实现
            String token = "mock_token_" + System.currentTimeMillis();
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
        // 先从 Redis 获取
        String redisKey = WechatOaConstants.RedisKey.ACCESS_TOKEN + accountId;
        String token = stringRedisTemplate.opsForValue().get(redisKey);

        if (token != null) {
            return token;
        }

        // Redis 没有则从数据库获取
        WechatAccount account = getById(accountId);
        if (account == null) {
            log.warn("公众号不存在, accountId={}", accountId);
            return null;
        }

        // 检查是否过期
        if (account.getAccessToken() != null
                && account.getTokenExpireTime() != null
                && account.getTokenExpireTime().isAfter(LocalDateTime.now())) {
            token = account.getAccessToken();
            // 重新写入 Redis
            long seconds =
                    java.time.Duration.between(LocalDateTime.now(), account.getTokenExpireTime())
                            .getSeconds();
            stringRedisTemplate
                    .opsForValue()
                    .set(redisKey, token, seconds, java.util.concurrent.TimeUnit.SECONDS);
            return token;
        }

        // Token 过期，刷新
        refreshAccessToken(accountId);
        return stringRedisTemplate.opsForValue().get(redisKey);
    }
}
