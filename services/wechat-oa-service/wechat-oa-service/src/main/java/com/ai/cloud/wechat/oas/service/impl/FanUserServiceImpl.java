package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;
import com.ai.cloud.wechat.oas.dao.mapper.FanUserMapper;
import com.ai.cloud.wechat.oas.service.IFanUserService;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 粉丝用户 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FanUserServiceImpl extends ServiceImpl<FanUserMapper, FanUser>
        implements IFanUserService {

    private final WechatApiClient wechatApiClient;
    private final IWechatAccountService wechatAccountService;

    @Override
    public boolean syncFansFromWechat(Long accountId) {
        String accessToken = wechatAccountService.getValidAccessToken(accountId);
        if (accessToken == null) {
            log.error("获取 access_token 失败, accountId={}", accountId);
            return false;
        }

        try {
            String nextOpenId = null;
            int totalCount = 0;

            do {
                JSONObject response = wechatApiClient.getFans(accessToken, nextOpenId);
                if (response == null || response.getInteger("errcode") != null) {
                    log.error("获取粉丝列表失败, accountId={}", accountId);
                    return false;
                }

                JSONObject data = response.getJSONObject("data");
                if (data == null) {
                    break;
                }

                JSONArray openids = data.getJSONArray("openid");
                if (openids != null && !openids.isEmpty()) {
                    for (int i = 0; i < openids.size(); i++) {
                        String openid = openids.getString(i);

                        LambdaQueryWrapper<FanUser> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(FanUser::getAccountId, accountId).eq(FanUser::getOpenId, openid);
                        FanUser fan = getOne(wrapper, false);

                        if (fan == null) {
                            fan = new FanUser();
                            fan.setAccountId(accountId);
                            fan.setOpenId(openid);
                            fan.setSubscribeTime(LocalDateTime.now());
                            fan.setCreateTime(LocalDateTime.now());
                            save(fan);
                        }

                        totalCount++;
                    }
                }

                nextOpenId = response.getString("next_openid");
            } while (nextOpenId != null && !nextOpenId.isEmpty());

            log.info("同步粉丝列表成功, accountId={}, 总数={}", accountId, totalCount);
            return true;
        } catch (Exception e) {
            log.error("同步粉丝列表异常, accountId={}", accountId, e);
            return false;
        }
    }
}
