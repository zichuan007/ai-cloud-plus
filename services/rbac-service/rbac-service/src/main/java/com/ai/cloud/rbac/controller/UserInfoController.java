package com.ai.cloud.rbac.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.controller.BaseController;
import com.ai.cloud.common.core.response.SingleResponse;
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
    public SingleResponse<UserInfo> getCurrentUserInfo() {

        UserInfo userInfo = UserContextHolder.getUserInfo();
        // 如果用户未登录，这里返回空值，错误处理由全局异常处理器处理
        return SingleResponse.success(userInfo);
    }

    @GetMapping("/has-admin-role")
    public SingleResponse<Boolean> hasAdminRole() {

        boolean isAdmin = UserContextHolder.isAdmin();
        return SingleResponse.success(isAdmin);
    }

    @GetMapping("/has-role")
    public SingleResponse<Boolean> hasRole(String roleCode) {

        boolean hasRole = UserContextHolder.hasRole(roleCode);
        return SingleResponse.success(hasRole);
    }

    @GetMapping("/current-id")
    public SingleResponse<Long> getCurrentUserId() {

        Long userId = UserContextHolder.getUserId();
        // 如果用户未登录，这里返回空值，错误处理由全局异常处理器处理
        return SingleResponse.success(userId);
    }

    @GetMapping("/current-username")
    public SingleResponse<String> getCurrentUsername() {

        String username = UserContextHolder.getUsername();
        // 如果用户未登录，这里返回空值，错误处理由全局异常处理器处理
        return SingleResponse.success(username);
    }
}
