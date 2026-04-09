package com.ai.cloud.rbac.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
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
import com.ai.cloud.common.core.response.EnhancedResult;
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

    /** 工号生成器前缀 */
    private static final String USER_NO_PREFIX = "EMP";

    /** 工号日期格式 */
    private static final DateTimeFormatter USER_NO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    /** 分页查询用户列表 */
    @GetMapping("/page")
    public EnhancedResult<List<UserDto>> getUserList(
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

        return EnhancedResult.successPage(
                userDtoList,
                userPage.getTotal(),
                (int) userPage.getSize(),
                (int) userPage.getCurrent());
    }

    /** 查询用户详情 */
    @GetMapping("/{id}")
    public EnhancedResult<UserDto> getUserById(@PathVariable Long id) {

        User user = userService.getById(id);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }
        UserDto userDto = convertToDto(user);
        return EnhancedResult.success(userDto);
    }

    /** 新增用户 */
    @PostMapping
    public EnhancedResult<String> addUser(@RequestBody User user) {

        // 自动生成工号
        if (user.getUserNo() == null || user.getUserNo().isEmpty()) {
            user.setUserNo(generateUserNo());
        }

        boolean result = userService.save(user);
        if (result) {
            return EnhancedResult.success("新增用户成功");
        } else {
            return EnhancedResult.error("新增用户失败");
        }
    }

    /** 修改用户 */
    @PutMapping("/{id}")
    public EnhancedResult<String> updateUser(@PathVariable Long id, @RequestBody User user) {

        user.setId(id);
        boolean result = userService.updateById(user);
        if (result) {
            return EnhancedResult.success("修改用户成功");
        } else {
            return EnhancedResult.error("修改用户失败");
        }
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public EnhancedResult<String> deleteUser(@PathVariable Long id) {

        boolean result = userService.removeById(id);
        if (result) {
            return EnhancedResult.success("删除用户成功");
        } else {
            return EnhancedResult.error("删除用户失败");
        }
    }

    /** 批量删除用户 */
    @PostMapping("/batch-delete")
    public EnhancedResult<String> batchDeleteUsers(@RequestBody List<Long> ids) {

        boolean result = userService.removeBatchByIds(ids);
        if (result) {
            return EnhancedResult.success("批量删除用户成功");
        } else {
            return EnhancedResult.error("批量删除用户失败");
        }
    }

    /** 重置用户密码 */
    @PutMapping("/{id}/password")
    public EnhancedResult<String> resetUserPassword(
            @PathVariable Long id, @RequestBody Map<String, String> passwordData) {

        User user = userService.getById(id);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }

        String newPassword = passwordData.get("password");
        if (newPassword == null || newPassword.isEmpty()) {
            return EnhancedResult.error("新密码不能为空");
        }

        // 更新密码（需要加密）
        user.setPassword(userService.encodePassword(newPassword));
        boolean result = userService.updateById(user);
        if (result) {
            return EnhancedResult.success("重置密码成功");
        } else {
            return EnhancedResult.error("重置密码失败");
        }
    }

    /** 分配用户角色 */
    @PutMapping("/{id}/roles")
    public EnhancedResult<String> assignUserRoles(
            @PathVariable Long id, @RequestBody Map<String, List<Long>> roleData) {

        User user = userService.getById(id);
        if (user == null) {
            return EnhancedResult.notFound("用户不存在");
        }

        List<Long> roleIds = roleData.get("roleIds");
        user.setRoleIds(
                roleIds != null
                        ? roleIds.stream().map(String::valueOf).collect(Collectors.joining(","))
                        : null);
        boolean result = userService.updateById(user);
        if (result) {
            return EnhancedResult.success("分配角色成功");
        } else {
            return EnhancedResult.error("分配角色失败");
        }
    }

    /**
     * 生成用户工号. 规则：EMP + 年月(6位) + 序号(4位)，如 EMP2026040001
     *
     * @return 工号
     */
    private String generateUserNo() {
        String datePart = LocalDate.now().format(USER_NO_DATE_FMT);
        // 查询当月最大序号
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.likeRight("user_no", USER_NO_PREFIX + datePart)
                .orderByDesc("user_no")
                .last("LIMIT 1");
        User lastUser = userService.getOne(wrapper, false);
        int seq = 1;
        if (lastUser != null && lastUser.getUserNo() != null) {
            String lastSeq =
                    lastUser.getUserNo().substring(USER_NO_PREFIX.length() + datePart.length());
            try {
                seq = Integer.parseInt(lastSeq) + 1;
            } catch (NumberFormatException e) {
                seq = 1;
            }
        }
        return String.format("%s%s%04d", USER_NO_PREFIX, datePart, seq);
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
        dto.setUserNo(user.getUserNo());
        dto.setUsername(user.getUsername());
        dto.setPassword(user.getPassword());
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
