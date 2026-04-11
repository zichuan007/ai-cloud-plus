package com.ai.cloud.wechat.oas.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;
import com.ai.cloud.wechat.oas.dao.mapper.WechatMenuMapper;
import com.ai.cloud.wechat.oas.service.IWechatMenuService;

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
public class WechatMenuServiceImpl extends ServiceImpl<WechatMenuMapper, WechatMenu>
        implements IWechatMenuService {

    @Override
    public List<WechatMenu> getMenuTree(Long accountId) {
        QueryWrapper<WechatMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId).orderByAsc("sort").orderByAsc("id");
        return list(wrapper);
    }

    @Override
    public boolean publishMenu(Long accountId) {
        // TODO: 调用微信 API 发布菜单
        List<WechatMenu> menus = getMenuTree(accountId);
        if (menus.isEmpty()) {
            log.warn("菜单为空, accountId={}", accountId);
            return false;
        }

        // 更新状态为已发布
        for (WechatMenu menu : menus) {
            menu.setStatus(1);
            updateById(menu);
        }

        log.info("发布菜单成功, accountId={}", accountId);
        return true;
    }
}
