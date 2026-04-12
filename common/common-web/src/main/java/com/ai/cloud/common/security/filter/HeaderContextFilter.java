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
import com.ai.cloud.common.security.util.UserContextHolder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 网关透传上下文过滤器 从 Gateway 透传的 HTTP Header 中提取用户信息，填充到 UserContextHolder 优先使用 Header 方式，兼容旧版 JWT 解析方式
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class HeaderContextFilter extends OncePerRequestFilter implements Ordered {

    private final UserDetailsService userDetailsService;

    /** Gateway 透传的 Header 常量 */
    private static final String HEADER_USER_ID = "X-User-Id";

    private static final String HEADER_USERNAME = "X-Username";
    private static final String HEADER_DEPT_ID = "X-Dept-Id";
    private static final String HEADER_IS_ADMIN = "X-Is-Admin";
    private static final String HEADER_TRACE_ID = "X-Trace-Id";
    private static final String HEADER_SIGNATURE = "X-Gateway-Signature";
    private static final String HEADER_TIMESTAMP = "X-Gateway-Timestamp";

    /** MDC Trace ID Key */
    private static final String MDC_TRACE_ID = "traceId";

    /** 网关签名密钥（生产环境应使用环境变量） */
    private static final String GATEWAY_SIGN_SECRET =
            System.getenv().getOrDefault("GATEWAY_SIGN_SECRET", "gateway-sign-secret-change-me");

    /** 签名有效期（毫秒） */
    private static final long SIGNATURE_MAX_AGE_MS = 5000;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. 优先从 Header 获取用户信息（Gateway 透传模式）
            String userIdStr = request.getHeader(HEADER_USER_ID);
            String username = request.getHeader(HEADER_USERNAME);
            String deptIdStr = request.getHeader(HEADER_DEPT_ID);
            String traceId = request.getHeader(HEADER_TRACE_ID);

            // 隐患 2 修复：若未检测到 TraceId（如直连调试、内部调用），自动生成兜底 TraceId
            if (!org.springframework.util.StringUtils.hasText(traceId)) {
                traceId = java.util.UUID.randomUUID().toString().replace("-", "");
            }

            // 设置 Trace ID 到 MDC（用于日志追踪）
            org.slf4j.MDC.put(MDC_TRACE_ID, traceId);

            if (StringUtils.hasText(userIdStr) && StringUtils.hasText(username)) {
                // Gateway 透传模式：验证签名
                String signature = request.getHeader(HEADER_SIGNATURE);
                String timestampStr = request.getHeader(HEADER_TIMESTAMP);

                if (StringUtils.hasText(signature) && StringUtils.hasText(timestampStr)) {
                    try {
                        long timestamp = Long.parseLong(timestampStr);
                        boolean valid =
                                com.ai.cloud.common.util.GatewaySignatureUtil.verifySignature(
                                        userIdStr,
                                        username,
                                        timestamp,
                                        signature,
                                        GATEWAY_SIGN_SECRET,
                                        SIGNATURE_MAX_AGE_MS);
                        if (!valid) {
                            log.warn("网关签名验证失败: userId={}, username={}", userIdStr, username);
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"code\":401,\"message\":\"网关签名验证失败\"}");
                            return;
                        }
                    } catch (NumberFormatException e) {
                        log.warn("网关签名时间戳格式错误: {}", timestampStr);
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":401,\"message\":\"签名时间戳格式错误\"}");
                        return;
                    }
                } else {
                    // 开发环境允许无签名（生产环境应禁止）
                    log.debug("未提供网关签名，跳过验证（开发模式）");
                }

                // Gateway 透传模式：直接使用 Header 中的用户信息
                Long userId = Long.parseLong(userIdStr);
                Long deptId = StringUtils.hasText(deptIdStr) ? Long.parseLong(deptIdStr) : null;
                boolean isAdmin = "true".equalsIgnoreCase(request.getHeader(HEADER_IS_ADMIN));

                UserInfo userInfo =
                        UserInfo.builder()
                                .id(userId)
                                .username(username)
                                .deptId(deptId)
                                .isAdmin(isAdmin)
                                .build();

                UserContextHolder.setUserInfo(userInfo);

                // 设置 Spring Security 上下文（兼容需要 Security 认证的组件）
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    try {
                        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails, null, userDetails.getAuthorities());
                        authToken.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    } catch (Exception e) {
                        // 如果 UserDetailsService 加载失败，使用最小化认证对象
                        log.debug("UserDetailsService 加载失败，使用最小化认证: {}", e.getMessage());
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        username, null, java.util.Collections.emptyList());
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }

                log.debug(
                        "Header 上下文设置成功: userId={}, username={}, deptId={}",
                        userId,
                        username,
                        deptId);
            } else {
                // 2. 兼容模式：没有 Header 时，尝试从 JWT 解析（旧版直接调用后端服务的场景）
                log.debug("未检测到 Gateway 透传 Header，尝试 JWT 兼容模式");
            }

            filterChain.doFilter(request, response);

        } catch (NumberFormatException e) {
            log.warn("Header 用户信息格式错误: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"用户信息格式错误\"}");
        } catch (Exception e) {
            log.error("Header 上下文过滤器处理异常: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"认证信息处理失败\"}");
        } finally {
            // 请求结束后清理上下文，防止内存泄漏
            UserContextHolder.clear();
            org.slf4j.MDC.remove(MDC_TRACE_ID);
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 5;
    }
}
