package com.ai.cloud.common.security.interceptor;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.security.permission.PermissionMapping;
import com.ai.cloud.common.security.permission.PermissionRegistry;
import com.ai.cloud.common.security.util.UserContextHolder;

import lombok.extern.slf4j.Slf4j;

/**
 * 统一权限拦截器 根据 URL + HTTP Method 匹配所需权限，校验当前用户是否拥有该权限
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
public class PermissionInterceptor implements HandlerInterceptor {

    private final List<PermissionMapping> mappings = new ArrayList<>();
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public PermissionInterceptor(List<PermissionRegistry> registries) {
        if (registries != null) {
            for (PermissionRegistry registry : registries) {
                List<PermissionMapping> m = registry.getMappings();
                if (m != null) {
                    mappings.addAll(m);
                }
            }
        }
        log.info("PermissionInterceptor 初始化完成，共加载 {} 条权限映射", mappings.size());
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String uri = request.getRequestURI();
        String method = request.getMethod();

        String requiredPermission = findRequiredPermission(uri, method);
        if (requiredPermission == null) {
            return true;
        }

        UserInfo userInfo = UserContextHolder.getUserInfo();
        if (userInfo == null) {
            writeResponse(response, 401, "用户未登录");
            return false;
        }

        if (Boolean.TRUE.equals(userInfo.getIsAdmin())) {
            return true;
        }

        if (userInfo.hasPermission(requiredPermission)) {
            return true;
        }

        log.warn(
                "权限不足: userId={}, uri={}, method={}, required={}",
                userInfo.getId(),
                uri,
                method,
                requiredPermission);
        writeResponse(response, 403, "权限不足");
        return false;
    }

    private String findRequiredPermission(String uri, String method) {
        for (PermissionMapping mapping : mappings) {
            if (pathMatcher.match(mapping.getUrlPattern(), uri)) {
                String m = mapping.getHttpMethod();
                if ("*".equals(m) || m.equalsIgnoreCase(method)) {
                    return mapping.getPermission();
                }
            }
        }
        return null;
    }

    private void writeResponse(HttpServletResponse response, int status, String message)
            throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter()
                .write(
                        String.format(
                                "{\"code\":%d,\"message\":\"%s\"}",
                                status, message.replace("\"", "\\\"")));
    }
}
