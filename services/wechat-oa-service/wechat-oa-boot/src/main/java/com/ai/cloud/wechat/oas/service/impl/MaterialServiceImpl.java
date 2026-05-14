package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.dao.entity.Material;
import com.ai.cloud.wechat.oas.dao.mapper.MaterialMapper;
import com.ai.cloud.wechat.oas.service.IMaterialService;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;

import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material>
        implements IMaterialService {

    private final WechatApiClient wechatApiClient;
    private final IWechatAccountService wechatAccountService;

    @Override
    public boolean uploadToWechat(Long id) {
        Material material = getById(id);
        if (material == null) {
            log.warn("素材不存在, id={}", id);
            return false;
        }

        String accessToken = wechatAccountService.getValidAccessToken(material.getAccountId());
        if (accessToken == null) {
            log.error("获取 access_token 失败, accountId={}", material.getAccountId());
            return false;
        }

        try {
            // 调用微信 API 上传素材
            String type = material.getType() != null ? material.getType().toString() : "1";
            JSONObject response =
                    wechatApiClient.uploadMaterial(accessToken, type, material.getFileUrl());

            if (response != null && response.containsKey("media_id")) {
                String mediaId = response.getString("media_id");
                material.setMediaId(mediaId);
                material.setIsPermanent(1);
                material.setUpdateTime(LocalDateTime.now());
                updateById(material);

                log.info("上传素材成功, id={}, mediaId={}", id, mediaId);
                return true;
            } else {
                log.error("上传素材失败, id={}, response={}", id, response);
                return false;
            }
        } catch (Exception e) {
            log.error("上传素材异常, id={}", id, e);
            return false;
        }
    }
}
