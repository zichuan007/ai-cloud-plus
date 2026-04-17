package com.ai.cloud.wechat.oas.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.WechatMenu;

/**
 * 自定义菜单 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IWechatMenuService extends IService<WechatMenu> {

    /**
     * 获取菜单树
     *
     * @param accountId 公众号ID
     * @return 菜单列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<WechatMenu> getMenuTree(Long accountId);

    /**
     * 发布菜单到微信
     *
     * @param accountId 公众号ID
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean publishMenu(Long accountId);
}
