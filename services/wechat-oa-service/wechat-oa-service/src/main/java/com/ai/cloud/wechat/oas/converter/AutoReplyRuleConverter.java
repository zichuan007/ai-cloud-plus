package com.ai.cloud.wechat.oas.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.ai.cloud.wechat.oas.api.dto.AutoReplyRuleDto;
import com.ai.cloud.wechat.oas.dao.entity.AutoReplyRule;

/**
 * 自动回复规则转换器
 * 负责 AutoReplyRule 实体与 AutoReplyRuleDto 之间的转换
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class AutoReplyRuleConverter {

    /**
     * 将单个实体转换为 DTO
     *
     * @param entity 自动回复规则实体
     * @return 自动回复规则 DTO，若实体为空则返回 null
     */
    public AutoReplyRuleDto toDTO(AutoReplyRule entity) {
        if (entity == null) {
            return null;
        }
        AutoReplyRuleDto dto = new AutoReplyRuleDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * 将实体列表转换为 DTO 列表
     *
     * @param entities 自动回复规则实体列表
     * @return 自动回复规则 DTO 列表，若列表为空则返回空集合
     */
    public List<AutoReplyRuleDto> toDTOList(List<AutoReplyRule> entities) {
        if (entities == null) {
            return Collections.emptyList();
        }
        return entities.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
