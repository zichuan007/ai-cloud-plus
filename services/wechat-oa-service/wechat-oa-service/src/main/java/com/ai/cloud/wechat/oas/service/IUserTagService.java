package com.ai.cloud.wechat.oas.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.UserTag;

/**
 * 用户标签 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IUserTagService extends IService<UserTag> {

    /**
     * 同步微信标签
     *
     * @param accountId 公众号ID
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean syncTagsFromWechat(Long accountId);
}
