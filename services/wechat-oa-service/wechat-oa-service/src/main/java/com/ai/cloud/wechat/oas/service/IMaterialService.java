package com.ai.cloud.wechat.oas.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.Material;

/**
 * 素材 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public interface IMaterialService extends IService<Material> {

    /**
     * 上传素材到微信
     *
     * @param id 素材ID
     * @return 是否成功
     */
    boolean uploadToWechat(Long id);
}
