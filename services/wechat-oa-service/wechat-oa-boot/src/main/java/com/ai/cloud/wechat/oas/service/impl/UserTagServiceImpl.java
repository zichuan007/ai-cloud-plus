package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.dao.entity.UserTag;
import com.ai.cloud.wechat.oas.dao.mapper.UserTagMapper;
import com.ai.cloud.wechat.oas.service.IUserTagService;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户标签 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserTagServiceImpl extends ServiceImpl<UserTagMapper, UserTag>
        implements IUserTagService {

    private final WechatApiClient wechatApiClient;
    private final IWechatAccountService wechatAccountService;

    @Override
    public boolean syncTagsFromWechat(Long accountId) {
        String accessToken = wechatAccountService.getValidAccessToken(accountId);
        if (accessToken == null) {
            log.error("获取 access_token 失败, accountId={}", accountId);
            return false;
        }

        try {
            JSONObject response = wechatApiClient.getTags(accessToken);
            if (response == null || !response.containsKey("tags")) {
                log.error("获取微信标签失败, accountId={}", accountId);
                return false;
            }

            JSONArray tagsArray = response.getJSONArray("tags");
            if (tagsArray == null || tagsArray.isEmpty()) {
                log.info("微信标签为空, accountId={}", accountId);
                return true;
            }

            // 同步到数据库
            for (int i = 0; i < tagsArray.size(); i++) {
                JSONObject tagJson = tagsArray.getJSONObject(i);
                Long tagId = tagJson.getLong("id");
                String tagName = tagJson.getString("name");

                UserTag tag = getById(tagId);
                if (tag == null) {
                    tag = new UserTag();
                    tag.setId(tagId);
                    tag.setAccountId(accountId);
                    tag.setName(tagName);
                    tag.setCreateTime(LocalDateTime.now());
                    save(tag);
                } else {
                    tag.setName(tagName);
                    tag.setUpdateTime(LocalDateTime.now());
                    updateById(tag);
                }
            }

            log.info("同步微信标签成功, accountId={}, 标签数={}", accountId, tagsArray.size());
            return true;
        } catch (Exception e) {
            log.error("同步微信标签异常, accountId={}", accountId, e);
            return false;
        }
    }
}
