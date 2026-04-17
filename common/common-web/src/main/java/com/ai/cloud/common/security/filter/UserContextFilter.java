package com.ai.cloud.common.security.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.common.util.GatewaySignatureUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * 用户上下文过滤器 (业务层) 职责： 1. 从网关透传的 Header 中提取用户信息。 2. 验证网关签名 (防止伪造)。 3. 填充 UserContextHolder
 * (ThreadLocal) 供业务代码使用。 4. 设置 MDC TraceId 供日志追踪使用。
 *
 * <p>注意：此过滤器不处理 Spring Security 认证，仅负责业务上下文。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class UserContextFilter extends OncePerRequestFilter {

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

    /** 网关签名密钥（从 application.yml 读取） */
    @Value("${gateway.security.sign-secret:gateway-sign-secret-change-me}")
    private String gatewaySignSecret;

    /** 签名有效期（毫秒） */
    @Value("${gateway.security.signature-max-age-ms:5000}")
    private long signatureMaxAgeMs;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. 提取 Header
            String userIdStr = request.getHeader(HEADER_USER_ID);
            String username = request.getHeader(HEADER_USERNAME);
            String deptIdStr = request.getHeader(HEADER_DEPT_ID);
            String traceId = request.getHeader(HEADER_TRACE_ID);

            // 兜底 TraceId
            if (!StringUtils.hasText(traceId)) {
                traceId = java.util.UUID.randomUUID().toString().replace("-", "");
            }
            org.slf4j.MDC.put(MDC_TRACE_ID, traceId);

            // 2. 如果 Header 中有用户信息，进行验证并填充上下文
            if (StringUtils.hasText(userIdStr) && StringUtils.hasText(username)) {

                // 2.1 签名验证
                if (!verifySignature(request, userIdStr, username, response)) {
                    return; // 验证失败，响应已写入
                }

                // 2.2 填充业务上下文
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

                log.debug("用户业务上下文设置成功: userId={}, username={}", userId, username);
            } else {
                log.debug("未检测到网关透传 Header，跳过业务上下文设置");
            }

            filterChain.doFilter(request, response);

        } catch (NumberFormatException e) {
            log.warn("Header 用户信息格式错误: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"用户信息格式错误\"}");
        } catch (Exception e) {
            log.error("用户上下文过滤器处理异常: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"认证信息处理失败\"}");
        } finally {
            // 清理 ThreadLocal
            UserContextHolder.clear();
            org.slf4j.MDC.remove(MDC_TRACE_ID);
        }
    }

    /** 验证网关签名 */
    private boolean verifySignature(
            HttpServletRequest request,
            String userId,
            String username,
            HttpServletResponse response)
            throws IOException {

        String signature = request.getHeader(HEADER_SIGNATURE);
        String timestampStr = request.getHeader(HEADER_TIMESTAMP);

        // 如果提供了签名，则必须验证通过
        if (StringUtils.hasText(signature) && StringUtils.hasText(timestampStr)) {
            try {
                long timestamp = Long.parseLong(timestampStr);
                boolean valid =
                        GatewaySignatureUtil.verifySignature(
                                userId,
                                username,
                                timestamp,
                                signature,
                                gatewaySignSecret,
                                signatureMaxAgeMs);

                if (!valid) {
                    log.warn("网关签名验证失败: userId={}, username={}", userId, username);
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"网关签名验证失败\"}");
                    return false;
                }
            } catch (NumberFormatException e) {
                log.warn("网关签名时间戳格式错误: {}", timestampStr);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"签名时间戳格式错误\"}");
                return false;
            }
        } else {
            // 开发环境允许无签名
            log.debug("未提供网关签名，跳过验证（开发模式）");
        }
        return true;
    }
}
