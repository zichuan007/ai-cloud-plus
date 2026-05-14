package com.ai.cloud.wechat.oas.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.FanUser;

/**
 * 粉丝用户 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IFanUserService extends IService<FanUser> {

    /**
     * 从微信同步粉丝列表
     *
     * @param accountId 公众号ID
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean syncFansFromWechat(Long accountId);
}
