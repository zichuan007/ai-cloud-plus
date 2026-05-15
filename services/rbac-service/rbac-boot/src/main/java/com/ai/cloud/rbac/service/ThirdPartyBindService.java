package com.ai.cloud.rbac.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;
import com.ai.cloud.rbac.service.thirdparty.DingtalkContactClient;
import com.ai.cloud.rbac.service.thirdparty.FeishuContactClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 第三方通讯录绑定服务（独立 Bean，确保 @Async 代理生效）
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThirdPartyBindService {

    private final UserMapper userMapper;
    private final FeishuContactClient feishuContactClient;
    private final DingtalkContactClient dingtalkContactClient;

    @Async
    public void asyncBindThirdPartyIds(Long userId, String phone) {
        log.info("开始异步绑定第三方 ID: userId={}, phone={}", userId, phone);
        try {
            String feishuOpenId = feishuContactClient.getOpenIdByMobile(phone);
            if (feishuOpenId != null) {
                User updateUser = new User();
                updateUser.setFeishuOpenId(feishuOpenId);
                userMapper.update(updateUser, new UpdateWrapper<User>().eq("id", userId));
                log.info("飞书 ID 绑定成功: userId={}, openId={}", userId, feishuOpenId);
            }

            String dingtalkUserId = dingtalkContactClient.getUserIdByMobile(phone);
            if (dingtalkUserId != null) {
                User updateUser = new User();
                updateUser.setDingtalkUserid(dingtalkUserId);
                userMapper.update(updateUser, new UpdateWrapper<User>().eq("id", userId));
                log.info("钉钉 ID 绑定成功: userId={}, userid={}", userId, dingtalkUserId);
            }
        } catch (Exception e) {
            log.error("异步绑定第三方 ID 失败: userId={}, phone={}", userId, phone, e);
        }
    }
}
