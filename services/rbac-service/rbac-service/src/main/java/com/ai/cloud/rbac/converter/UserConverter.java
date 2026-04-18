package com.ai.cloud.rbac.converter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.rbac.dao.entity.User;

/**
 * 用户模块转换器 负责 User Entity 与 UserDto 之间的转换，包含密码脱敏逻辑。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class UserConverter {

    /**
     * 将单个用户实体转换为 DTO (密码自动置空脱敏)
     *
     * @param user 用户实体对象
     * @return UserDto 用户数据传输对象
     */
    public UserDto toDTO(User user) {
        if (user == null) {
            return null;
        }
        UserDto dto = new UserDto();
        BeanUtils.copyProperties(user, dto);
        // 敏感数据脱敏：密码置空
        dto.setPassword(null);
        return dto;
    }

    /**
     * 将用户实体列表转换为 DTO 列表
     *
     * @param users 用户实体对象列表
     * @return List<UserDto> 用户数据传输对象列表
     */
    public List<UserDto> toDTOList(List<User> users) {
        if (users == null) {
            return null;
        }
        return users.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
