package com.ai.cloud.gateway.filter;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;

import com.ai.cloud.common.id.snowflake.IdGenerator;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * 网关统一鉴权过滤器 在网关层统一解析 JWT Token，提取用户信息并通过 Header 透传给下游服务 下游服务无需重复解析 JWT，直接从 Header 获取用户信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
public class GlobalAuthFilter implements GlobalFilter, Ordered {

    /**
     * JWT 密钥（与后端服务保持一致）
     */
    private static final String JWT_SECRET =
            "022bdc63c3c5a45879ee6581508b9d03adfec4a4658c0ab3d722e50c91a351c42c231cf43bb8f86998202bd301ec52239a74fc0c9a9aeccce604743367c9646b";

    /**
     * 白名单路径（无需鉴权）
     */
    private static final String[] WHITE_LIST = {
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/captcha",
            "/api/forgot-password/**",
            "/api/wechat-oa/callback/**",
            "/actuator/**",
            "/doc.html",
            "/webjars/**",
            "/swagger-resources/**",
            "/v3/api-docs/**"
    };

    /**
     * Header 常量
     */
    private static final String HEADER_USER_ID = "X-User-Id";

    private static final String HEADER_USERNAME = "X-Username";
    private static final String HEADER_DEPT_ID = "X-Dept-Id";
    private static final String HEADER_IS_ADMIN = "X-Is-Admin";
    private static final String HEADER_TRACE_ID = "X-Trace-Id";
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String HEADER_SIGNATURE = "X-Gateway-Signature";
    private static final String HEADER_TIMESTAMP = "X-Gateway-Timestamp";

    /**
     * 网关签名密钥（生产环境应使用环境变量）
     */
    private static final String GATEWAY_SIGN_SECRET =
            System.getenv().getOrDefault("GATEWAY_SIGN_SECRET", "gateway-sign-secret-change-me");

    /**
     * 签名有效期（毫秒）
     */
    private static final long SIGNATURE_MAX_AGE_MS = 5000;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // 1. 白名单路径直接放行
        if (isWhiteList(path)) {
            return addTraceIdAndForward(exchange, chain);
        }

        // 2. 获取并验证 Token
        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            return unauthorizedResponse(exchange, "未提供认证令牌");
        }

        // 3. 解析 Token
        try {
            Claims claims = parseToken(token);
            if (claims == null) {
                return unauthorizedResponse(exchange, "认证令牌已过期或无效");
            }

            // 4. 提取用户信息
            Long userId = claims.get("userId", Long.class);
            String username = claims.getSubject();
            Long deptId = claims.get("deptId", Long.class);
            Boolean isAdmin = claims.get("isAdmin", Boolean.class);

            if (userId == null) {
                return unauthorizedResponse(exchange, "认证令牌格式错误");
            }

            // 5. 生成 Trace ID
            String traceId = IdGenerator.nextIdStr();

            // 6. 生成网关签名（防止伪造 Header）
            long timestamp = System.currentTimeMillis();
            String userIdStr = String.valueOf(userId);
            String signature = com.ai.cloud.common.util.GatewaySignatureUtil.generateSignature(
                    userIdStr, username, timestamp, GATEWAY_SIGN_SECRET);

            // 7. 将用户信息注入 Header 透传给下游
            // 确保 isAdmin 始终有值 ("true" 或 "false")，防止下游解析 null 报错
            String isAdminStr = (isAdmin != null && isAdmin) ? "true" : "false";
            String deptIdStr = (deptId != null) ? String.valueOf(deptId) : "";

            ServerHttpRequest mutatedRequest =
                    request.mutate()
                            .header(HEADER_USER_ID, userIdStr)
                            .header(HEADER_USERNAME, username)
                            .header(HEADER_TRACE_ID, traceId)
                            .header(HEADER_DEPT_ID, deptIdStr)
                            .header(HEADER_IS_ADMIN, isAdminStr)
                            .header(HEADER_SIGNATURE, signature)
                            .header(HEADER_TIMESTAMP, String.valueOf(timestamp))
                            .build();

            log.debug(
                    "网关鉴权通过: userId={}, username={}, path={}, traceId={}",
                    userId,
                    username,
                    path,
                    traceId);

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            log.error("网关鉴权失败: path={}, error={}", path, e.getMessage());
            return unauthorizedResponse(exchange, "认证令牌解析失败");
        }
    }

    @Override
    public int getOrder() {
        // 在限流过滤器之后执行
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    /**
     * 判断是否为白名单路径
     */
    private boolean isWhiteList(String path) {

        for (String pattern : WHITE_LIST) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从请求头提取 Token
     */
    private String extractToken(ServerHttpRequest request) {

        String bearerToken = request.getHeaders().getFirst(HEADER_AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        // 兼容 URL 参数传递 token
        String tokenParam = request.getQueryParams().getFirst("token");
        if (StringUtils.hasText(tokenParam)) {
            try {
                return URLDecoder.decode(tokenParam, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                return tokenParam;
            }
        }
        return null;
    }

    /**
     * 解析 JWT Token
     */
    private Claims parseToken(String token) {

        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }

    /**
     * 添加 Trace ID 并放行（白名单路径）
     */
    private Mono<Void> addTraceIdAndForward(ServerWebExchange exchange, GatewayFilterChain chain) {

        String traceId = IdGenerator.nextIdStr();
        ServerHttpRequest mutatedRequest =
                exchange.getRequest().mutate().header(HEADER_TRACE_ID, traceId).build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    /**
     * 返回 401 未授权响应
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {

        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        String body =
                String.format("{\"code\":401,\"message\":\"%s\"}", message.replace("\"", "\\\""));
        return exchange.getResponse()
                .writeWith(
                        Mono.just(
                                exchange.getResponse()
                                        .bufferFactory()
                                        .wrap(body.getBytes(StandardCharsets.UTF_8))));
    }

}
