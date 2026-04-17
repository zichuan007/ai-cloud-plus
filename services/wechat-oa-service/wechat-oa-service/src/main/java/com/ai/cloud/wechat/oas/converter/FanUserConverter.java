package com.ai.cloud.wechat.oas.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.ai.cloud.wechat.oas.api.dto.FanUserDto;
import com.ai.cloud.wechat.oas.dao.entity.FanUser;

/**
 * 粉丝用户转换器
 * 负责 FanUser 实体与 FanUserDto 之间的转换
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class FanUserConverter {

    /**
     * 将单个实体转换为 DTO
     *
     * @param entity 粉丝用户实体
     * @return 粉丝用户 DTO，若实体为空则返回 null
     */
    public FanUserDto toDTO(FanUser entity) {
        if (entity == null) {
            return null;
        }
        FanUserDto dto = new FanUserDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * 将实体列表转换为 DTO 列表
     *
     * @param entities 粉丝用户实体列表
     * @return 粉丝用户 DTO 列表，若列表为空则返回空集合
     */
    public List<FanUserDto> toDTOList(List<FanUser> entities) {
        if (entities == null) {
            return Collections.emptyList();
        }
        return entities.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
