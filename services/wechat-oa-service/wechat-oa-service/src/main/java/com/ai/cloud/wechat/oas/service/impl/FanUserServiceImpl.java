package com.ai.cloud.wechat.oas.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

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
 * @version V2.0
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
            // 第一步：收集所有 OpenID
            List<String> allOpenIds = new ArrayList<>();
            String nextOpenId = null;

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
                        allOpenIds.add(openids.getString(i));
                    }
                }

                nextOpenId = response.getString("next_openid");
            } while (nextOpenId != null && !nextOpenId.isEmpty());

            log.info("获取到 {} 个粉丝 OpenID, accountId={}", allOpenIds.size(), accountId);

            // 第二步：批量获取用户详情 (每次最多 100 个)
            int batchSize = 100;
            int syncedCount = 0;

            for (int i = 0; i < allOpenIds.size(); i += batchSize) {
                int end = Math.min(i + batchSize, allOpenIds.size());
                List<String> batchOpenIds = allOpenIds.subList(i, end);

                // 构建批量获取请求
                JSONArray userList = new JSONArray();
                for (String openId : batchOpenIds) {
                    JSONObject userObj = new JSONObject();
                    userObj.put("openid", openId);
                    userObj.put("lang", "zh_CN");
                    userList.add(userObj);
                }

                JSONObject batchResponse = wechatApiClient.batchGetUserInfo(accessToken, userList);
                if (batchResponse == null || batchResponse.getInteger("errcode") != null) {
                    log.error("批量获取用户详情失败, accountId={}", accountId);
                    continue;
                }

                JSONArray userInfoList = batchResponse.getJSONArray("user_info_list");
                if (userInfoList != null) {
                    for (int j = 0; j < userInfoList.size(); j++) {
                        JSONObject userInfo = userInfoList.getJSONObject(j);
                        saveOrUpdateFanUser(accountId, userInfo);
                        syncedCount++;
                    }
                }

                // 避免频繁调用微信 API
                if (i + batchSize < allOpenIds.size()) {
                    Thread.sleep(200);
                }
            }

            log.info("同步粉丝列表成功, accountId={}, 总数={}", accountId, syncedCount);
            return true;
        } catch (Exception e) {
            log.error("同步粉丝列表异常, accountId={}", accountId, e);
            return false;
        }
    }

    /**
     * 保存或更新粉丝用户信息
     */
    private void saveOrUpdateFanUser(Long accountId, JSONObject userInfo) {
        String openId = userInfo.getString("openid");
        if (openId == null || openId.isEmpty()) {
            return;
        }

        LambdaQueryWrapper<FanUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FanUser::getAccountId, accountId).eq(FanUser::getOpenId, openId);
        FanUser fan = getOne(wrapper, false);

        if (fan == null) {
            fan = new FanUser();
            fan.setAccountId(accountId);
            fan.setOpenId(openId);
            fan.setCreateTime(LocalDateTime.now());
        }

        fan.setUnionId(userInfo.getString("unionid"));
        fan.setNickname(userInfo.getString("nickname"));
        fan.setHeadImgUrl(userInfo.getString("headimgurl"));
        fan.setSex(userInfo.getInteger("sex"));
        fan.setCountry(userInfo.getString("country"));
        fan.setProvince(userInfo.getString("province"));
        fan.setCity(userInfo.getString("city"));
        fan.setLanguage(userInfo.getString("language"));
        fan.setSubscribeStatus(userInfo.getInteger("subscribe"));
        
        // 处理关注时间 (时间戳转 LocalDateTime)
        Long subscribeTime = userInfo.getLong("subscribe_time");
        if (subscribeTime != null) {
            fan.setSubscribeTime(
                    LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(subscribeTime), ZoneId.systemDefault()));
        }

        // 处理标签
        JSONArray tagidList = userInfo.getJSONArray("tagid_list");
        if (tagidList != null && !tagidList.isEmpty()) {
            fan.setTagIds(tagidList.toJSONString());
        }

        fan.setBlacklist(userInfo.getInteger("blacklist"));
        fan.setUpdateTime(LocalDateTime.now());

        saveOrUpdate(fan);
    }
}
