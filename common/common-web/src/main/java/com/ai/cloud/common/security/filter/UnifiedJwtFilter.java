package com.ai.cloud.common.security.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.core.Ordered;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.security.util.JwtUtil;
import com.ai.cloud.common.security.util.UserContextHolder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 统一JWT认证过滤器 用于在微服务中统一处理JWT认证和用户上下文设置 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UnifiedJwtFilter extends OncePerRequestFilter implements Ordered {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 从请求头中获取token
            String token = getToken(request);

            if (StringUtils.hasText(token)) {
                // 验证token是否有效
                boolean valid = jwtUtil.validateToken(token);
                log.debug(
                        "Token验证结果: {}, Token: {}",
                        valid,
                        token.substring(0, Math.min(20, token.length())));

                if (valid) {
                    // 解析token中的用户信息
                    String username = jwtUtil.getUsernameFromToken(token);
                    log.debug("解析出用户名: {}", username);

                    // 检查Spring Security上下文是否已有认证信息，避免重复处理
                    if (SecurityContextHolder.getContext().getAuthentication() == null) {
                        // 从UserDetailsService加载用户详情用于Spring Security认证
                        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                        // 创建认证对象
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails, null, userDetails.getAuthorities());

                        // 设置认证详情
                        authToken.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));

                        // 将认证信息设置到Spring Security上下文中
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }

                    // 获取用户ID用于后续操作
                    Long userId = jwtUtil.getUserIdFromToken(token);

                    // 将用户信息设置到上下文中，便于业务逻辑使用
                    UserInfo userInfo = UserInfo.builder().id(userId).username(username).build();

                    // 将用户信息设置到TTL中，支持跨线程传递
                    UserContextHolder.setUserInfo(userInfo);

                } else {
                    // Token无效，记录日志但不立即返回错误，因为某些路由可能不需要认证
                    log.warn("JWT Token无效: {}", token);
                }
            } else {
                // 没有token时清除用户上下文
                log.debug("请求中无Token");
                UserContextHolder.clear();
            }

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            // JWT解析或用户信息获取过程中出现异常
            log.error("JWT过滤器处理异常 [Token: {}]: {}", getToken(request), e.getMessage(), e);
            e.printStackTrace();
            handleInvalidToken(response);
            return;
        } finally {
            // 请求结束后清理TTL，防止内存泄漏
            UserContextHolder.clear();
        }
    }

    /** 从请求头中获取token */
    private String getToken(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /** 处理无效token响应 */
    private void handleInvalidToken(HttpServletResponse response) throws IOException {

        response.setStatus(org.springframework.http.HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"code\": 401, \"message\": \"无效的令牌\"}");
    }

    @Override
    public int getOrder() {
        // 在 HeaderContextFilter 之后执行（HeaderContextFilter 是 HIGHEST_PRECEDENCE + 5）
        // 作为备用方案，当 Header 中无用户信息时尝试 JWT 解析
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
