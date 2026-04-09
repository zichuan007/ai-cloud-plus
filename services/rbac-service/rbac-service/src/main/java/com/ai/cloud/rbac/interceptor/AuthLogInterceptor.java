package com.ai.cloud.rbac.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.security.util.UserContextHolder;

import lombok.extern.slf4j.Slf4j;

/** 认证日志拦截器 记录API访问日志，特别是认证相关的操作 */
@Slf4j
@Component
public class AuthLogInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public AuthLogInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String requestUri = request.getRequestURI();

        // 记录认证相关的请求日志
        if (requestUri.startsWith("/auth/")) {
            log.info("认证请求: {} {}", request.getMethod(), requestUri);
        }

        // 对于需要认证的请求，记录访问用户并设置用户上下文
        if (requiresAuth(requestUri) && !isAuthEndpoint(requestUri)) {
            String token = extractToken(request);
            if (StringUtils.hasText(token)) {
                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    Long userId = jwtUtil.getUserIdFromToken(token);

                    // 设置用户信息到上下文，供业务逻辑使用
                    UserInfo userInfo = new UserInfo();
                    userInfo.setId(userId);
                    userInfo.setUsername(username);
                    UserContextHolder.setUserInfo(userInfo);

                    log.debug(
                            "用户 {} (ID: {}) 访问: {} {}",
                            username,
                            userId,
                            request.getMethod(),
                            requestUri);
                } else {
                    log.warn("无效的JWT令牌: {}", requestUri);
                }
            } else {
                log.debug("未在请求头中找到JWT令牌: {}", requestUri);
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
        // 请求完成后清理用户上下文，防止内存泄漏
        UserContextHolder.clear();
    }

    /** 检查是否是需要认证的端点 */
    private boolean requiresAuth(String uri) {
        return !uri.startsWith("/auth/");
    }

    /** 检查是否是认证端点 */
    private boolean isAuthEndpoint(String uri) {
        return uri.startsWith("/auth/");
    }

    /** 从请求中提取JWT令牌 */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(Constants.JWT_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(Constants.JWT_PREFIX)) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
