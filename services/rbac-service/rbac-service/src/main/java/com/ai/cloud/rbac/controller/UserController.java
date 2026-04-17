package com.ai.cloud.rbac.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.cache.RedisUtil;
import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.idempotent.annotation.Idempotent;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.rbac.api.dto.UserDto;
import com.ai.cloud.rbac.common.CacheConstants;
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

    /**
     * 分页查询用户列表
     *
     * @param page 页码，默认 1
     * @param pageSize 每页条数，默认 10
     * @param username 用户名（模糊查询，可选）
     * @param status 用户状态（可选）
     * @return EnhancedResult<List<UserDto>> 分页用户列表数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/page")
    @SentinelResource(value = "user_page", blockHandler = "userPageBlockHandler")
    public EnhancedResult<List<UserDto>> getUserList(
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

        return EnhancedResult.successPage(
                userDtoList,
                userPage.getTotal(),
                (int) userPage.getSize(),
                (int) userPage.getCurrent());
    }

    /**
     * 查询用户详情
     *
     * @param id 用户唯一标识ID
     * @return EnhancedResult<UserDto> 用户详情数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.QUERY, description = "查询用户详情")
    public EnhancedResult<UserDto> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }
        UserDto userDto = convertToDto(user);
        return EnhancedResult.success(userDto);
    }

    /**
     * 根据用户名查询用户 (供 Feign 调用)
     *
     * @param username 用户名
     * @return EnhancedResult<UserDto> 用户信息数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/username/{username}")
    public EnhancedResult<UserDto> getUserByUsername(@PathVariable String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }
        return EnhancedResult.success(convertToDto(user));
    }

    /**
     * 检查用户是否存在 (供 Feign 调用)
     *
     * @param username 用户名
     * @param email 邮箱（可选）
     * @return EnhancedResult<Boolean> 用户是否存在
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/exists")
    public EnhancedResult<Boolean> checkUserExists(
            @RequestParam String username, @RequestParam(required = false) String email) {
        boolean exists = false;
        if (username != null && !username.isEmpty()) {
            exists = userService.findByUsername(username) != null;
        } else if (email != null && !email.isEmpty()) {
            exists = userService.lambdaQuery().eq(User::getEmail, email).count() > 0;
        }
        return EnhancedResult.success(exists);
    }

    /**
     * 新增用户 (幂等性保护 + 操作日志)
     *
     * @param user 用户实体对象（需包含必要字段）
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    @Idempotent(expire = 5)
    @OperationLog(
            module = "用户管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增用户",
            recordParams = true)
    public EnhancedResult<String> addUser(@Valid @RequestBody User user) {
        if (user.getUserNo() == null || user.getUserNo().isEmpty()) {
            user.setUserNo(generateUserNoWithSnowflake());
        }

        boolean result = userService.save(user);
        return result ? EnhancedResult.success("新增用户成功") : EnhancedResult.error("新增用户失败");
    }

    /**
     * 修改用户 (操作日志 + 权限校验)
     *
     * @param id 用户唯一标识ID
     * @param user 用户更新数据对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(
            module = "用户管理",
            type = OperationLog.OperationType.UPDATE,
            description = "修改用户",
            recordParams = true)
    public EnhancedResult<String> updateUser(@PathVariable Long id, @RequestBody User user) {
        // ✅ 权限校验：非管理员只能修改自己
        checkPermission(id);

        user.setId(id);
        boolean result = userService.updateById(user);
        return result ? EnhancedResult.success("修改用户成功") : EnhancedResult.error("修改用户失败");
    }

    /**
     * 删除用户 (操作日志 + Redis 缓存清理 + 权限校验)
     *
     * @param id 用户唯一标识ID
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.DELETE, description = "删除用户")
    public EnhancedResult<String> deleteUser(@PathVariable Long id) {
        // 权限校验：只有管理员才能删除用户
        checkAdminPermission();

        boolean result = userService.removeById(id);
        if (result) {
            RedisUtil.delete("user:info:" + id);
            return EnhancedResult.success("删除用户成功");
        }
        return EnhancedResult.error("删除用户失败");
    }

    /**
     * 批量删除用户
     *
     * @param ids 用户ID列表
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.DELETE, description = "批量删除用户")
    public EnhancedResult<String> batchDeleteUsers(@RequestBody List<Long> ids) {
        // ✅ 权限校验：批量删除需要管理员权限
        checkAdminPermission();

        boolean result = userService.removeBatchByIds(ids);
        if (result) {
            for (Long id : ids) {
                RedisUtil.delete(CacheConstants.USER_INFO_KEY + id);
            }
            return EnhancedResult.success("批量删除用户成功");
        }
        return EnhancedResult.error("批量删除用户失败");
    }

    /**
     * 重置用户密码 (Sentinel 限流保护 + 权限校验)
     *
     * @param id 用户唯一标识ID
     * @param dto 包含新密码的DTO对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}/password")
    @SentinelResource(value = "reset_password", blockHandler = "resetPwdBlockHandler")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.UPDATE, description = "重置用户密码")
    public EnhancedResult<String> resetUserPassword(
            @PathVariable Long id, @Valid @RequestBody ResetPasswordDTO dto) {

        // ✅ 权限校验
        checkPermission(id);

        User user = userService.getById(id);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }

        String newPassword = dto.getPassword();
        if (newPassword == null || newPassword.isEmpty()) {
            return EnhancedResult.error("新密码不能为空");
        }

        user.setPassword(userService.encodePassword(newPassword));
        boolean result = userService.updateById(user);
        return result ? EnhancedResult.success("重置密码成功") : EnhancedResult.error("重置密码失败");
    }

    /**
     * 分配用户角色 (权限校验)
     *
     * @param id 用户唯一标识ID
     * @param dto 包含角色ID列表的DTO对象
     * @return EnhancedResult<String> 操作结果信息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}/roles")
    @OperationLog(module = "用户管理", type = OperationLog.OperationType.UPDATE, description = "分配用户角色")
    public EnhancedResult<String> assignUserRoles(
            @PathVariable Long id, @Valid @RequestBody AssignRolesDTO dto) {

        // ✅ 权限校验
        checkPermission(id);

        User user = userService.getById(id);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }

        List<Long> roleIds = dto.getRoleIds();
        user.setRoleIds(
                roleIds != null
                        ? roleIds.stream().map(String::valueOf).collect(Collectors.joining(","))
                        : null);
        boolean result = userService.updateById(user);
        return result ? EnhancedResult.success("分配角色成功") : EnhancedResult.error("分配角色失败");
    }

    /**
     * 查询可用用户列表 (用于下拉选择)
     *
     * @return EnhancedResult<List<UserDto>> 可用用户列表数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/available")
    public EnhancedResult<List<UserDto>> getAvailableUsers() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1) // 仅查询启用状态
                .eq("delete_flag", 0); // 未删除
        List<User> users = userService.list(wrapper);
        List<UserDto> dtoList = users.stream().map(this::convertToDto).collect(Collectors.toList());
        return EnhancedResult.success(dtoList);
    }

    /**
     * 批量查询用户 (供工作流引擎审批组配人使用)
     *
     * @param userIds 用户ID列表
     * @return EnhancedResult<List<UserDto>> 用户列表数据
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-query")
    public EnhancedResult<List<UserDto>> batchQueryUsers(@RequestBody List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return EnhancedResult.success(Collections.emptyList());
        }
        List<User> users = userService.listByIds(userIds);
        List<UserDto> dtoList = users.stream().map(this::convertToDto).collect(Collectors.toList());
        return EnhancedResult.success(dtoList);
    }

    /** 权限校验辅助方法 非管理员只能操作自己的数据 */
    private void checkPermission(Long targetUserId) {
        UserInfo userInfo = UserContextHolder.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException("用户未登录");
        }

        // 如果是管理员，直接通过
        if (Boolean.TRUE.equals(userInfo.getIsAdmin())) {
            return;
        }

        // 非管理员只能操作自己的数据
        if (!userInfo.getId().equals(targetUserId)) {
            throw new BusinessException("无权操作其他用户数据");
        }
    }

    /** 管理员权限校验 只有管理员才能删除用户 */
    private void checkAdminPermission() {
        UserInfo userInfo = UserContextHolder.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException("用户未登录");
        }

        if (!Boolean.TRUE.equals(userInfo.getIsAdmin())) {
            throw new BusinessException("只有管理员才能执行此操作");
        }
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
        // ✅ 使用 BeanUtils 替代 15 行手动 set
        BeanUtils.copyProperties(user, dto);
        // 特殊处理：密码置空 (脱敏)
        dto.setPassword(null);
        return dto;
    }

    /** Sentinel 重置密码接口降级方法 */
    public EnhancedResult<String> resetPwdBlockHandler(
            Long id, ResetPasswordDTO dto, BlockException ex) {
        return EnhancedResult.error(429, "操作过于频繁，请稍后再试");
    }

    /** Sentinel 用户分页接口降级方法 */
    public EnhancedResult<List<UserDto>> userPageBlockHandler(
            Integer page, Integer pageSize, String username, Integer status, BlockException ex) {
        return EnhancedResult.error(429, "查询过于频繁，请稍后再试");
    }

    /** 重置密码请求 DTO */
    @lombok.Data
    public static class ResetPasswordDTO {
        @NotBlank(message = "新密码不能为空")
        private String password;
    }

    /** 分配角色请求 DTO */
    @lombok.Data
    public static class AssignRolesDTO {
        @NotEmpty(message = "角色ID列表不能为空")
        private List<Long> roleIds;
    }
}
