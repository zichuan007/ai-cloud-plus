package com.ai.cloud.rbac.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.MultiResponse;
import com.ai.cloud.common.core.response.SingleResponse;
import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IUserService;

import lombok.RequiredArgsConstructor;

/**
 * 用户控制器 提供用户CRUD等API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController extends BaseController {

    private final IUserService userService;

    /** 分页查询用户列表 */
    @GetMapping("/page")
    public MultiResponse<UserDto> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        // 创建分页对象
        Page<User> pageObj = new Page<>(page, pageSize);

        // 构建查询条件
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like("username", username);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<User> userPage = userService.page(pageObj, wrapper);

        // 手动转换为DTO分页结果
        List<UserDto> userDtoList =
                userPage.getRecords().stream().map(this::convertToDto).collect(Collectors.toList());

        // 直接从IPage获取数据并创建MultiResponse，不使用任何工具类转换
        return MultiResponse.success(
                userDtoList,
                userPage.getTotal(),
                (int) userPage.getSize(),
                (int) userPage.getCurrent());
    }

    /** 查询用户详情 */
    @GetMapping("/{id}")
    public SingleResponse<UserDto> getUserById(@PathVariable Long id) {

        User user = userService.getById(id);
        if (user == null) {
            // 这里仍然返回空数据，错误处理由全局异常处理器处理
            return SingleResponse.empty();
        }
        UserDto userDto = convertToDto(user);
        return SingleResponse.success(userDto);
    }

    /** 新增用户 */
    @PostMapping
    public SingleResponse<String> addUser(@RequestBody User user) {

        // 使用标准的save方法而不是createUser
        boolean result = userService.save(user);
        if (result) {
            return SingleResponse.success("新增用户成功");
        } else {
            return SingleResponse.success("新增用户失败");
        }
    }

    /** 修改用户 */
    @PutMapping("/{id}")
    public SingleResponse<String> updateUser(@PathVariable Long id, @RequestBody User user) {

        user.setId(id);
        boolean result = userService.updateById(user);
        if (result) {
            return SingleResponse.success("修改用户成功");
        } else {
            return SingleResponse.success("修改用户失败");
        }
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public SingleResponse<String> deleteUser(@PathVariable Long id) {

        boolean result = userService.removeById(id);
        if (result) {
            return SingleResponse.success("删除用户成功");
        } else {
            return SingleResponse.success("删除用户失败");
        }
    }

    /** 批量删除用户 */
    @PostMapping("/batch-delete")
    public SingleResponse<String> batchDeleteUsers(@RequestBody List<Long> ids) {

        boolean result = userService.removeBatchByIds(ids);
        if (result) {
            return SingleResponse.success("批量删除用户成功");
        } else {
            return SingleResponse.success("批量删除用户失败");
        }
    }

    /**
     * 将User实体转换为UserDto
     *
     * @param user User实体
     * @return UserDto
     */
    private UserDto convertToDto(User user) {
        if (user == null) {
            return null;
        }
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPassword(user.getPassword());
        dto.setNickname(user.getNickname());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setGender(user.getGender());
        dto.setStatus(user.getStatus());
        dto.setDeptId(user.getDeptId());
        dto.setRoleIds(user.getRoleIds());
        dto.setCreateTime(user.getCreatedTime());
        dto.setUpdateTime(user.getUpdatedTime());
        dto.setDeleted(user.getDeleted());
        return dto;
    }
}
