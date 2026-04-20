package com.ai.cloud.rbac.converter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.ai.cloud.rbac.api.dto.UserCreateDTO;
import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.rbac.api.dto.UserUpdateDTO;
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

    /**
     * 将创建 DTO 转换为 User 实体
     *
     * @param dto 用户创建请求
     * @return User 用户实体对象
     */
    public User toCreateEntity(UserCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        return user;
    }

    /**
     * 将更新 DTO 的字段合并到现有 User 实体
     *
     * @param dto 用户更新请求
     * @param existingUser 现有用户实体
     * @return User 更新后的用户实体
     */
    public User mergeUpdateDTO(UserUpdateDTO dto, User existingUser) {
        if (dto == null || existingUser == null) {
            return existingUser;
        }
        // 仅覆盖 DTO 中非空字段，避免覆盖服务器管理的字段
        if (dto.getNickname() != null) {
            existingUser.setNickname(dto.getNickname());
        }
        if (dto.getEmail() != null) {
            existingUser.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            existingUser.setPhone(dto.getPhone());
        }
        if (dto.getAvatar() != null) {
            existingUser.setAvatar(dto.getAvatar());
        }
        if (dto.getGender() != null) {
            existingUser.setGender(dto.getGender());
        }
        if (dto.getStatus() != null) {
            existingUser.setStatus(dto.getStatus());
        }
        if (dto.getDepartmentId() != null) {
            existingUser.setDepartmentId(dto.getDepartmentId());
        }
        if (dto.getRoleIds() != null) {
            existingUser.setRoleIds(dto.getRoleIds());
        }
        return existingUser;
    }
}
