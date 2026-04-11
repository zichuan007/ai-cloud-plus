package com.ai.cloud.wechat.oas.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.wechat.oas.dao.entity.Article;

/**
 * 图文文章 Service 接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public interface IArticleService extends IService<Article> {

    /**
     * 发布图文
     *
     * @param id 图文ID
     * @return 是否成功
     */
    boolean publishArticle(Long id);

    /**
     * 保存为草稿
     *
     * @param article 图文对象
     * @return 是否成功
     */
    boolean saveDraft(Article article);
}
