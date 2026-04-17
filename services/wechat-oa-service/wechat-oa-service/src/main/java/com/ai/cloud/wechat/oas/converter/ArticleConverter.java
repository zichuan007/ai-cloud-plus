package com.ai.cloud.wechat.oas.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.ai.cloud.wechat.oas.api.dto.ArticleDto;
import com.ai.cloud.wechat.oas.dao.entity.Article;

/**
 * 图文文章转换器
 * 负责 Article 实体与 ArticleDto 之间的转换
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class ArticleConverter {

    /**
     * 将单个实体转换为 DTO
     *
     * @param entity 图文文章实体
     * @return 图文文章 DTO，若实体为空则返回 null
     */
    public ArticleDto toDTO(Article entity) {
        if (entity == null) {
            return null;
        }
        ArticleDto dto = new ArticleDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * 将实体列表转换为 DTO 列表
     *
     * @param entities 图文文章实体列表
     * @return 图文文章 DTO 列表，若列表为空则返回空集合
     */
    public List<ArticleDto> toDTOList(List<Article> entities) {
        if (entities == null) {
            return Collections.emptyList();
        }
        return entities.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
