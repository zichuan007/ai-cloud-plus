package com.ai.cloud.wechat.oas.converter;

import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;

/**
 * 微信菜单 JSON 转换器 负责将 WechatMenu 实体列表转换为微信 API 所需的 JSON 格式 遵循开闭原则 (OCP)，隔离微信 API 格式变更对业务逻辑的影响
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
public final class MenuJsonConverter {

    private MenuJsonConverter() {}

    /**
     * 将菜单列表转换为微信菜单 JSON 字符串
     *
     * @param menus 菜单实体列表
     * @return JSON 字符串
     */
    public static String toWechatMenuJson(List<WechatMenu> menus) {
        JSONObject root = new JSONObject();
        JSONArray buttons = new JSONArray();

        // 1. 过滤出父级菜单
        List<WechatMenu> parentMenus =
                menus.stream()
                        .filter(
                                m ->
                                        m.getParentId() == null
                                                || Constants.ROOT_PARENT_ID.equals(m.getParentId()))
                        .collect(Collectors.toList());

        // 2. 遍历构建 JSON
        for (WechatMenu parent : parentMenus) {
            JSONObject button = buildButton(parent, menus);
            buttons.add(button);
        }

        root.put("button", buttons);
        return root.toJSONString();
    }

    /** 构建单个按钮 JSON */
    private static JSONObject buildButton(WechatMenu menu, List<WechatMenu> allMenus) {
        JSONObject button = new JSONObject();
        button.put("name", menu.getName());
        button.put("type", menu.getActionType());
        button.put("url", menu.getUrl());
        button.put("key", menu.getMenuKey());

        // 查找子菜单
        List<WechatMenu> children =
                allMenus.stream()
                        .filter(m -> menu.getId().equals(m.getParentId()))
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
            // 父级菜单如果有子菜单，通常不需要 type/url/key，但在微信 API 中，
            // 如果父级有 sub_button，则 type/url/key 会被忽略，保留也无妨，或者清空。
            // 这里保持原样，由微信 API 决定行为。
        }

        return button;
    }
}
