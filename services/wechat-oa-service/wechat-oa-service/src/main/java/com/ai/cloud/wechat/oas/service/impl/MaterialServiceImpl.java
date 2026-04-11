package com.ai.cloud.wechat.oas.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.dao.entity.Material;
import com.ai.cloud.wechat.oas.dao.mapper.MaterialMapper;
import com.ai.cloud.wechat.oas.service.IMaterialService;

import lombok.extern.slf4j.Slf4j;

/**
 * 素材 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material>
        implements IMaterialService {

    @Override
    public boolean uploadToWechat(Long id) {
        Material material = getById(id);
        if (material == null) {
            log.warn("素材不存在, id={}", id);
            return false;
        }

        // TODO: 调用微信 API 上传素材
        material.setIsPermanent(1);
        material.setMediaId("mock_media_id_" + id);

        return updateById(material);
    }
}
