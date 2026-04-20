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
    private static final String HEADER_DATA_SCOPE = "X-Data-Scope";
    private static final String HEADER_TRACE_ID = "X-Trace-Id";
    private static final String HEADER_SIGNATURE = "X-Gateway-Signature";
    private static final String HEADER_TIMESTAMP = "X-Gateway-Timestamp";

    /** MDC Trace ID Key */
    private static final String MDC_TRACE_ID = "traceId";

    /** 网关签名密钥（从 application.yml 读取） */
    @Value("${gateway.security.sign-secret}")
    private String gatewaySignSecret;

    /** 签名有效期（毫秒） */
    @Value("${gateway.security.signature-max-age-ms:5000}")
    private long signatureMaxAgeMs;

    /** 启动时校验签名密钥已配置 */
    @javax.annotation.PostConstruct
    public void validateSignSecret() {
        if (gatewaySignSecret == null
                || "gateway-sign-secret-change-me".equals(gatewaySignSecret)) {
            log.error(
                    "⚠️ 安全警告：网关签名密钥未配置或使用默认值！请在 application.yml 或 Nacos 中配置"
                            + " gateway.security.sign-secret");
            // 为了兼容本地开发调试，此处仅打印日志不阻断启动，但在生产环境必须修改
        }
    }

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
                Integer dataScope = null;
                String dataScopeStr = request.getHeader(HEADER_DATA_SCOPE);
                if (StringUtils.hasText(dataScopeStr)) {
                    try {
                        dataScope = Integer.parseInt(dataScopeStr);
                    } catch (NumberFormatException e) {
                        log.warn("Header 数据权限格式错误: {}", dataScopeStr);
                    }
                }

                // 2.3 从 Redis 获取数据权限关联的部门 ID 列表 (dataScope=3 或 5 时)
                java.util.List<Long> dataScopeDeptIds = null;
                if (dataScope != null && (dataScope == 3 || dataScope == 5)) {
                    String key = "user:data_scope:depts:" + userId;
                    dataScopeDeptIds =
                            com.ai.cloud.common.cache.RedisUtil.get(key, java.util.List.class);
                }

                UserInfo userInfo =
                        UserInfo.builder()
                                .id(userId)
                                .username(username)
                                .deptId(deptId)
                                .isAdmin(isAdmin)
                                .dataScope(dataScope)
                                .dataScopeDeptIds(dataScopeDeptIds)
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

        // 强制要求签名和签名时间戳
        if (!StringUtils.hasText(signature) || !StringUtils.hasText(timestampStr)) {
            log.warn("缺少网关签名或时间戳: userId={}, username={}", userId, username);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"缺少网关签名\"}");
            return false;
        }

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
        return true;
    }
}
