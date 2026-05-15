package com.ai.cloud.wechat.oas.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.converter.MenuJsonConverter;
import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;
import com.ai.cloud.wechat.oas.dao.mapper.WechatMenuMapper;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;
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
    private final IWechatAccountService wechatAccountService;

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

        // 构建微信菜单 JSON (使用转换器)
        String menuJson = MenuJsonConverter.toWechatMenuJson(menus);

        // 调用微信 API 发布菜单
        String accessToken = wechatAccountService.getValidAccessToken(accountId);
        if (accessToken == null) {
            log.error("获取 access_token 失败, accountId={}", accountId);
            return false;
        }

        boolean success = wechatApiClient.publishMenu(accessToken, menuJson);
        if (success) {
            // 更新状态为已发布
            menus.forEach(m -> m.setStatus(WechatOaConstants.AccountStatus.NORMAL));
            updateBatchById(menus);
            log.info("发布菜单成功, accountId={}", accountId);
        } else {
            log.error("发布菜单失败, accountId={}", accountId);
        }

        return success;
    }
}
