package com.ai.cloud.wechat.oas.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.wechat.oas.api.WechatApiClient;
import com.ai.cloud.wechat.oas.api.constant.WechatOaConstants;
import com.ai.cloud.wechat.oas.dao.entity.Article;
import com.ai.cloud.wechat.oas.dao.mapper.ArticleMapper;
import com.ai.cloud.wechat.oas.service.IArticleService;
import com.ai.cloud.wechat.oas.service.IWechatAccountService;

import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article>
        implements IArticleService {

    private final WechatApiClient wechatApiClient;
    private final IWechatAccountService wechatAccountService;

    @Override
    public boolean publishArticle(Long id) {
        Article article = getById(id);
        if (article == null) {
            log.warn("图文不存在, id={}", id);
            return false;
        }

        String accessToken = wechatAccountService.getValidAccessToken(article.getAccountId());
        if (accessToken == null) {
            log.error("获取 access_token 失败, accountId={}", article.getAccountId());
            return false;
        }

        try {
            // 构建群发图文消息 JSON
            JSONObject json = new JSONObject();
            json.put(
                    "filter",
                    new JSONObject() {
                        {
                            put("is_to_all", true);
                        }
                    });

            JSONObject mpnews = new JSONObject();
            mpnews.put("media_id", article.getMediaId());
            json.put("mpnews", mpnews);

            json.put("msgtype", "mpnews");
            json.put("send_ignore_reprint", 0);

            // 调用微信 API 发布图文
            boolean success = wechatApiClient.publishArticle(accessToken, json.toJSONString());
            if (success) {
                article.setStatus(WechatOaConstants.ArticleStatus.PUBLISHED);
                article.setPublishTime(LocalDateTime.now());
                article.setUpdateTime(LocalDateTime.now());
                updateById(article);
                log.info("发布图文成功, id={}", id);
            } else {
                log.error("发布图文失败, id={}", id);
            }

            return success;
        } catch (Exception e) {
            log.error("发布图文异常, id={}", id, e);
            return false;
        }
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
