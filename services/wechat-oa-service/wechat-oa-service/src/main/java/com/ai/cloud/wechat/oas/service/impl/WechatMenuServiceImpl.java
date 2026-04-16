package com.ai.cloud.wechat.oas.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;
import com.ai.cloud.wechat.oas.dao.mapper.WechatMenuMapper;
import com.ai.cloud.wechat.oas.service.IWechatMenuService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 自定义菜单 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatMenuServiceImpl extends ServiceImpl<WechatMenuMapper, WechatMenu>
        implements IWechatMenuService {

    private final WechatApiClient wechatApiClient;

    @Override
    public List<WechatMenu> getMenuTree(Long accountId) {
        QueryWrapper<WechatMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId).orderByAsc("sort").orderByAsc("id");
        return list(wrapper);
    }

    @Override
    public boolean publishMenu(Long accountId) {
        List<WechatMenu> menus = getMenuTree(accountId);
        if (menus.isEmpty()) {
            log.warn("菜单为空, accountId={}", accountId);
            return false;
        }

        // 构建微信菜单 JSON
        String menuJson = buildWechatMenuJson(menus);

        // 调用微信 API 发布菜单
        String accessToken = wechatApiClient.getAccessToken();
        if (accessToken == null) {
            log.error("获取 access_token 失败, accountId={}", accountId);
            return false;
        }

        boolean success = wechatApiClient.publishMenu(accessToken, menuJson);
        if (success) {
            // 更新状态为已发布
            for (WechatMenu menu : menus) {
                menu.setStatus(1);
                updateById(menu);
            }
            log.info("发布菜单成功, accountId={}", accountId);
        } else {
            log.error("发布菜单失败, accountId={}", accountId);
        }

        return success;
    }

    /** 构建微信菜单 JSON */
    private String buildWechatMenuJson(List<WechatMenu> menus) {
        JSONObject root = new JSONObject();
        JSONArray buttons = new JSONArray();

        // 按父级分组
        List<WechatMenu> parentMenus =
                menus.stream()
                        .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                        .collect(Collectors.toList());

        for (WechatMenu parent : parentMenus) {
            JSONObject button = new JSONObject();
            button.put("name", parent.getName());
            button.put("type", parent.getActionType());
            button.put("url", parent.getUrl());
            button.put("key", parent.getMenuKey());

            // 子菜单
            List<WechatMenu> children =
                    menus.stream()
                            .filter(m -> parent.getId().equals(m.getParentId()))
                            .collect(Collectors.toList());

            if (!children.isEmpty()) {
                JSONArray subButtons = new JSONArray();
                for (WechatMenu child : children) {
                    JSONObject subButton = new JSONObject();
                    subButton.put("type", child.getActionType());
                    subButton.put("name", child.getName());
                    subButton.put("url", child.getUrl());
                    subButton.put("key", child.getMenuKey());
                    subButtons.add(subButton);
                }
                button.put("sub_button", subButtons);
            }

            buttons.add(button);
        }

        root.put("button", buttons);
        return root.toJSONString();
    }
}
