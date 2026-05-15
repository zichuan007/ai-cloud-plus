package com.ai.cloud.rbac.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.VerificationCode;
import com.ai.cloud.rbac.dao.mapper.VerificationCodeMapper;
import com.ai.cloud.rbac.service.IVerificationCodeService;

import cn.hutool.core.util.RandomUtil;
import lombok.RequiredArgsConstructor;

/**
 * 验证码服务实现类 提供验证码生成、校验等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class VerificationCodeServiceImpl
        extends ServiceImpl<VerificationCodeMapper, VerificationCode>
        implements IVerificationCodeService {

    private final VerificationCodeMapper verificationCodeMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public String generateCode(String email, String type, int expireMinutes) {
        // 检查在指定时间内是否已经发送过验证码
        List<VerificationCode> existingCodes =
                verificationCodeMapper.selectUnusedByEmailAndType(email, type);

        // 检查最近的验证码是否还在60秒内（防止频繁发送）
        if (!existingCodes.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lastSendTime = existingCodes.get(0).getCreateTime();
            long secondsSinceLastSend = java.time.Duration.between(lastSendTime, now).getSeconds();

            if (secondsSinceLastSend < 60) {
                throw new BusinessException("请稍后再试，60秒内只能发送一次验证码");
            }
        }

        // 生成6位随机数字验证码
        String code = RandomUtil.randomNumbers(6);

        // 创建验证码实体
        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setEmail(email);
        verificationCode.setCode(code);
        verificationCode.setType(type);
        verificationCode.setUsed(false);
        verificationCode.setExpireTime(LocalDateTime.now().plusMinutes(expireMinutes));

        verificationCodeMapper.insert(verificationCode);

        // 同时存入Redis缓存，便于快速查询和控制频率
        String cacheKey = CacheConstants.VERIFICATION_CODE_KEY + type + ":" + email;
        redisTemplate.opsForValue().set(cacheKey, code, expireMinutes, TimeUnit.MINUTES);

        return code;
    }

    @Override
    public VerificationCode validateCode(String email, String type, String code) {
        // 先从Redis缓存中验证，如果缓存没有再从数据库验证
        String cacheKey = CacheConstants.VERIFICATION_CODE_KEY + type + ":" + email;
        String cachedCode = redisTemplate.opsForValue().get(cacheKey);

        if (cachedCode != null && cachedCode.equals(code)) {
            // 从数据库中查找对应的验证码
            VerificationCode verificationCode =
                    verificationCodeMapper.selectUnusedByEmailTypeAndCode(email, type, code);

            if (verificationCode != null
                    && !verificationCode.getUsed()
                    && verificationCode.getExpireTime().isAfter(LocalDateTime.now())) {
                return verificationCode;
            }
        }

        // 如果Redis中没有或者验证失败，直接从数据库验证
        VerificationCode verificationCode =
                verificationCodeMapper.selectUnusedByEmailTypeAndCode(email, type, code);

        if (verificationCode == null) {
            throw new BusinessException("验证码不存在或已失效");
        }

        if (verificationCode.getUsed()) {
            throw new BusinessException("验证码已被使用");
        }

        if (verificationCode.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("验证码已过期");
        }

        return verificationCode;
    }

    @Override
    public boolean markAsUsed(Long codeId) {
        // 原子 CAS 更新，防止并发重复使用
        int result = verificationCodeMapper.atomicMarkAsUsed(codeId);
        if (result > 0) {
            VerificationCode code = verificationCodeMapper.selectById(codeId);
            if (code != null) {
                String cacheKey =
                        CacheConstants.VERIFICATION_CODE_KEY
                                + code.getType()
                                + ":"
                                + code.getEmail();
                redisTemplate.delete(cacheKey);
            }
            return true;
        }
        return false;
    }

    @Override
    public void cleanupExpiredCodes() {

        verificationCodeMapper.deleteExpiredCodes(LocalDateTime.now());
    }
}
