package com.ai.cloud.common.security.filter;

import java.io.IOException;
import java.util.Collections;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import lombok.extern.slf4j.Slf4j;

/**
 * 网关认证过滤器 (Security 层) 职责： 1. 从网关透传的 Header 中提取用户 ID。 2. 直接构建 Spring Security 认证对象 (不查库，信任网关)。 3.
 * 设置 SecurityContextHolder，使 @PreAuthorize 等注解生效。
 *
 * <p>注意：此过滤器必须在 SecurityConfig 中手动注册，不能加 @Component 避免重复注册。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
public class GatewayAuthFilter extends OncePerRequestFilter {

    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USERNAME = "X-Username";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String userId = request.getHeader(HEADER_USER_ID);
        String username = request.getHeader(HEADER_USERNAME);

        // 只要 Header 里有用户 ID，就认为是已登录 (信任网关)
        if (StringUtils.hasText(userId)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 构建认证对象
            // Principal: userId (用于业务识别)
            // Credentials: null (已认证，无需密码)
            // Authorities: 空列表 (如果需要细粒度权限，建议网关透传 X-Roles 并在此解析)
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 塞入 Security 上下文
            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("网关认证成功，设置 Security Context: userId={}", userId);
        }

        chain.doFilter(request, response);
    }
}
