package com.ai.cloud.rbac.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;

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

import com.ai.cloud.common.api.result.ApiResult;
import com.ai.cloud.common.api.result.PageResult;
import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.limit.annotation.Idempotent;
import com.ai.cloud.common.limit.annotation.RateLimit;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.service.IUserService;

import lombok.RequiredArgsConstructor;

/**
 * 用户控制器 提供用户CRUD等API接口 (已集成新通用组件)
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    private static final String USER_NO_PREFIX = "EMP";
    private static final DateTimeFormatter USER_NO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    /** 分页查询用户列表 (使用 ApiResult + PageResult) */
    @GetMapping("/page")
    @RateLimit(key = "user:page", limit = 100, period = 60)
    public ApiResult<PageResult<UserDto>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {

        Page<User> pageObj = new Page<>(page, pageSize);

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like("username", username);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }

        IPage<User> userPage = userService.page(pageObj, wrapper);

        List<UserDto> userDtoList =
                userPage.getRecords().stream().map(this::convertToDto).collect(Collectors.toList());

        PageResult<UserDto> result =
                PageResult.of(
                        userDtoList,
                        userPage.getTotal(),
                        userPage.getCurrent(),
                        userPage.getSize());

        return ApiResult.success(result);
    }

    /** 查询用户详情 */
    @GetMapping("/{id}")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.QUERY, description = "查询用户详情")
    public ApiResult<UserDto> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return ApiResult.error(404, "用户不存在");
        }
        UserDto userDto = convertToDto(user);
        return ApiResult.success(userDto);
    }

    /** 新增用户 (幂等性保护 + 操作日志) */
    @PostMapping
    @Idempotent(key = "#user.username", expire = 5)
    @OperationLog(
            module = "用户管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增用户",
            recordParams = true)
    public ApiResult<String> addUser(@Valid @RequestBody User user) {
        if (user.getUserNo() == null || user.getUserNo().isEmpty()) {
            user.setUserNo(generateUserNoWithSnowflake());
        }

        boolean result = userService.save(user);
        return result ? ApiResult.success("新增用户成功") : ApiResult.error("新增用户失败");
    }

    /** 修改用户 (操作日志) */
    @PutMapping("/{id}")
    @OperationLog(
            module = "用户管理",
            type = OperationLog.OperationType.UPDATE,
            description = "修改用户",
            recordParams = true)
    public ApiResult<String> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean result = userService.updateById(user);
        return result ? ApiResult.success("修改用户成功") : ApiResult.error("修改用户失败");
    }

    /** 删除用户 (操作日志 + Redis 缓存清理) */
    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.DELETE, description = "删除用户")
    public ApiResult<String> deleteUser(@PathVariable Long id) {
        boolean result = userService.removeById(id);
        if (result) {
            RedisUtil.delete("user:info:" + id);
            return ApiResult.success("删除用户成功");
        }
        return ApiResult.error("删除用户失败");
    }

    /** 批量删除用户 */
    @PostMapping("/batch-delete")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.DELETE, description = "批量删除用户")
    public ApiResult<String> batchDeleteUsers(@RequestBody List<Long> ids) {
        boolean result = userService.removeBatchByIds(ids);
        if (result) {
            for (Long id : ids) {
                RedisUtil.delete("user:info:" + id);
            }
            return ApiResult.success("批量删除用户成功");
        }
        return ApiResult.error("批量删除用户失败");
    }

    /** 重置用户密码 (限流保护) */
    @PutMapping("/{id}/password")
    @RateLimit(key = "user:resetPwd", limit = 10, period = 60)
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.UPDATE, description = "重置用户密码")
    public ApiResult<String> resetUserPassword(
            @PathVariable Long id, @RequestBody Map<String, String> passwordData) {

        User user = userService.getById(id);
        if (user == null) {
            return ApiResult.error(404, "用户不存在");
        }

        String newPassword = passwordData.get("password");
        if (newPassword == null || newPassword.isEmpty()) {
            return ApiResult.error("新密码不能为空");
        }

        user.setPassword(userService.encodePassword(newPassword));
        boolean result = userService.updateById(user);
        return result ? ApiResult.success("重置密码成功") : ApiResult.error("重置密码失败");
    }

    /** 分配用户角色 */
    @PutMapping("/{id}/roles")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.UPDATE, description = "分配用户角色")
    public ApiResult<String> assignUserRoles(
            @PathVariable Long id, @RequestBody Map<String, List<Long>> roleData) {

        User user = userService.getById(id);
        if (user == null) {
            return ApiResult.error(404, "用户不存在");
        }

        List<Long> roleIds = roleData.get("roleIds");
        user.setRoleIds(
                roleIds != null
                        ? roleIds.stream().map(String::valueOf).collect(Collectors.joining(","))
                        : null);
        boolean result = userService.updateById(user);
        return result ? ApiResult.success("分配角色成功") : ApiResult.error("分配角色失败");
    }

    /** 使用雪花算法生成用户工号 */
    private String generateUserNoWithSnowflake() {
        String datePart = LocalDate.now().format(USER_NO_DATE_FMT);
        long seq = IdGenerator.nextId() % 10000;
        return String.format("%s%s%04d", USER_NO_PREFIX, datePart, seq);
    }

    /** 将User实体转换为UserDto (敏感数据脱敏) */
    private UserDto convertToDto(User user) {
        if (user == null) {
            return null;
        }
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUserNo(user.getUserNo());
        dto.setUsername(user.getUsername());
        dto.setPassword(null);
        dto.setNickname(user.getNickname());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setGender(user.getGender());
        dto.setStatus(user.getStatus());
        dto.setDepartmentId(user.getDepartmentId());
        dto.setRoleIds(user.getRoleIds());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        dto.setDeleteFlag(user.getDeleteFlag());
        return dto;
    }
}
