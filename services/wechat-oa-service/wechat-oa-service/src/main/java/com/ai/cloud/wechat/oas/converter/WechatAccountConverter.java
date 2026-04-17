package com.ai.cloud.wechat.oas.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.ai.cloud.wechat.oas.api.dto.WechatAccountDto;
import com.ai.cloud.wechat.oas.dao.entity.WechatAccount;

/**
 * 微信公众号账号转换器
 * 负责 WechatAccount 实体与 WechatAccountDto 之间的转换
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class WechatAccountConverter {

    /**
     * 将单个实体转换为 DTO
     *
     * @param entity 微信公众号账号实体
     * @return 公众号账号 DTO，若实体为空则返回 null
     */
    public WechatAccountDto toDTO(WechatAccount entity) {
        if (entity == null) {
            return null;
        }
        WechatAccountDto dto = new WechatAccountDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * 将实体列表转换为 DTO 列表
     *
     * @param entities 微信公众号账号实体列表
     * @return 公众号账号 DTO 列表，若列表为空则返回空集合
     */
    public List<WechatAccountDto> toDTOList(List<WechatAccount> entities) {
        if (entities == null) {
            return Collections.emptyList();
        }
        return entities.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
