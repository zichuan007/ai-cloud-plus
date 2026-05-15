package com.ai.cloud.common.security.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import lombok.extern.slf4j.Slf4j;

/**
 * 网关认证过滤器 (Security 层) 职责： 1. 从网关透传的 Header 中提取用户信息和角色列表。 2. 构建 Spring Security 认证对象 (不查库，信任网关)。 3.
 * 设置 SecurityContextHolder，为下游权限拦截器提供认证上下文。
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
    private static final String HEADER_IS_ADMIN = "X-Is-Admin";
    private static final String HEADER_ROLES = "X-Roles";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String userId = request.getHeader(HEADER_USER_ID);
        String username = request.getHeader(HEADER_USERNAME);

        if (StringUtils.hasText(userId)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            List<GrantedAuthority> authorities = new ArrayList<>();

            String rolesHeader = request.getHeader(HEADER_ROLES);
            if (StringUtils.hasText(rolesHeader)) {
                for (String role : rolesHeader.split(",")) {
                    String trimmed = role.trim();
                    if (!trimmed.isEmpty()) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + trimmed));
                    }
                }
            } else {
                String isAdmin = request.getHeader(HEADER_IS_ADMIN);
                if ("true".equalsIgnoreCase(isAdmin)) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                }
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, authorities);

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("网关认证成功，设置 Security Context: userId={}, roles={}", userId, authorities);
        }

        chain.doFilter(request, response);
    }
}
