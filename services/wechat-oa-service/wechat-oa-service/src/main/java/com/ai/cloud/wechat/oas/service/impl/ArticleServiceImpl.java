package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.dao.entity.Article;
import com.ai.cloud.wechat.oas.dao.mapper.ArticleMapper;
import com.ai.cloud.wechat.oas.service.IArticleService;

import lombok.extern.slf4j.Slf4j;

/**
 * 图文文章 Service 实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article>
        implements IArticleService {

    @Override
    public boolean publishArticle(Long id) {
        Article article = getById(id);
        if (article == null) {
            log.warn("图文不存在, id={}", id);
            return false;
        }

        // TODO: 调用微信 API 发布图文
        article.setStatus(WechatOaConstants.ArticleStatus.PUBLISHED);
        article.setPublishTime(LocalDateTime.now());

        return updateById(article);
    }

    @Override
    public boolean saveDraft(Article article) {
        article.setStatus(WechatOaConstants.ArticleStatus.DRAFT);
        if (article.getId() == null) {
            return save(article);
        }
        return updateById(article);
    }
}
