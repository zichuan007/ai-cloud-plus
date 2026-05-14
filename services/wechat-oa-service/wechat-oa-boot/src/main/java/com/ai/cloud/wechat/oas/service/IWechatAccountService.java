package com.ai.cloud.wechat.oas.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.WechatAccount;

/**
 * 微信公众号账号 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IWechatAccountService extends IService<WechatAccount> {

    /**
     * 刷新 access_token
     *
     * @param accountId 公众号ID
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean refreshAccessToken(Long accountId);

    /**
     * 获取有效的 access_token（如果过期则自动刷新）
     *
     * @param accountId 公众号ID
     * @return access_token
     * @author libin
     * @date 2026-04-17 00:00
     */
    String getValidAccessToken(Long accountId);
}
