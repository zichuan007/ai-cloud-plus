package com.ai.cloud.wechat.oas.service;

import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.Material;

/**
 * 素材 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IMaterialService extends IService<Material> {

    /**
     * 上传素材（保存文件到本地并入库）
     *
     * @param accountId 公众号 ID
     * @param type 素材类型
     * @param name 素材名称
     * @param category 分类
     * @param file 上传文件
     * @return 是否成功
     * @author libin
     * @date 2026-05-15
     */
    boolean uploadMaterial(
            Long accountId, Integer type, String name, String category, MultipartFile file);

    /**
     * 上传素材到微信
     *
     * @param id 素材ID
     * @return 是否成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean uploadToWechat(Long id);
}
