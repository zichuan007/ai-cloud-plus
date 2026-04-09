package com.ai.cloud.rbac.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.rbac.dao.entity.UserInfo;
import com.ai.cloud.rbac.utils.UserContextHolder;

/**
 * 用户信息控制器 提供当前登录用户信息获取API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequestMapping("/api/user-info")
public class UserInfoController extends BaseController {

    @GetMapping("/current")
    public EnhancedResult<UserInfo> getCurrentUserInfo() {

        UserInfo userInfo = UserContextHolder.getUserInfo();
        return EnhancedResult.success(userInfo);
    }

    @GetMapping("/has-admin-role")
    public EnhancedResult<Boolean> hasAdminRole() {

        boolean isAdmin = UserContextHolder.isAdmin();
        return EnhancedResult.success(isAdmin);
    }

    @GetMapping("/has-role")
    public EnhancedResult<Boolean> hasRole(String roleCode) {

        boolean hasRole = UserContextHolder.hasRole(roleCode);
        return EnhancedResult.success(hasRole);
    }

    @GetMapping("/current-id")
    public EnhancedResult<Long> getCurrentUserId() {

        Long userId = UserContextHolder.getUserId();
        return EnhancedResult.success(userId);
    }

    @GetMapping("/current-username")
    public EnhancedResult<String> getCurrentUsername() {

        String username = UserContextHolder.getUsername();
        return EnhancedResult.success(username);
    }
}
