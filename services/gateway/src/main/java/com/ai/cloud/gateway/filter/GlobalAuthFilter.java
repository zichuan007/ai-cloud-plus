package com.ai.cloud.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.gateway.config.GatewaySecurityProperties;

import cn.hutool.crypto.SecureUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class GlobalAuthFilter implements GlobalFilter, Ordered {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final GatewaySecurityProperties securityProperties;

    @Value("${jwt.secret}")
    private String jwtSecret;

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

            // 4. 检查 Token 是否在黑名单中 (用户被禁用/登出)
            String tokenHash = SecureUtil.sha256(token);
            String blacklistKey = Constants.JWT_BLACKLIST_PREFIX + tokenHash;

            // 5. 检查用户是否被临时拉黑 (revokeAllUserSessions 设置)
            Long userIdFromClaims = claims.get("userId", Long.class);
            String userBlacklistKey = "user:blacklist:" + userIdFromClaims;

            return redisTemplate
                    .hasKey(blacklistKey)
                    .flatMap(
                            isTokenBlacklisted -> {
                                if (Boolean.TRUE.equals(isTokenBlacklisted)) {
                                    log.warn("网关拦截：Token 已在黑名单中, userId={}", userIdFromClaims);
                                    return unauthorizedResponse(exchange, "认证令牌已失效，请重新登录");
                                }
                                // 检查用户级别黑名单
                                return redisTemplate
                                        .hasKey(userBlacklistKey)
                                        .flatMap(
                                                isUserBlacklisted -> {
                                                    if (Boolean.TRUE.equals(isUserBlacklisted)) {
                                                        log.warn("网关拦截：用户已被临时拉黑, userId={}", userIdFromClaims);
                                                        return unauthorizedResponse(exchange, "认证令牌已失效，请重新登录");
                                                    }
                                                    return processTokenAndForward(
                                                            exchange, chain, request, claims, token, path);
                                                });
                            });

        } catch (Exception e) {
            log.error("网关鉴权失败: path={}, error={}", path, e.getMessage());
            return unauthorizedResponse(exchange, "认证令牌解析失败");
        }
    }

    /** Token 校验通过，处理并转发 */
    private Mono<Void> processTokenAndForward(
            ServerWebExchange exchange,
            GatewayFilterChain chain,
            ServerHttpRequest request,
            Claims claims,
            String token,
            String path) {

        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        Long deptId = claims.get("deptId", Long.class);
        Boolean isAdmin = claims.get("isAdmin", Boolean.class);
        Integer dataScope = claims.get("dataScope", Integer.class);

        if (userId == null) {
            return unauthorizedResponse(exchange, "认证令牌格式错误");
        }

        // 5. 生成 Trace ID
        String traceId = IdGenerator.nextIdStr();

        // 6. 生成网关签名（防止伪造 Header）
        long timestamp = System.currentTimeMillis();
        String userIdStr = String.valueOf(userId);
        String signature =
                com.ai.cloud.common.util.GatewaySignatureUtil.generateSignature(
                        userIdStr, username, timestamp, securityProperties.getSignSecret());

        // 7. 将用户信息注入 Header 透传给下游
        GatewaySecurityProperties.Headers headers = securityProperties.getHeaders();
        String isAdminStr = (isAdmin != null && isAdmin) ? "true" : "false";
        String deptIdStr = (deptId != null) ? String.valueOf(deptId) : "";
        String dataScopeStr = (dataScope != null) ? String.valueOf(dataScope) : "";

        ServerHttpRequest mutatedRequest =
                request.mutate()
                        .header(headers.getUserId(), userIdStr)
                        .header(headers.getUsername(), username)
                        .header(headers.getTraceId(), traceId)
                        .header(headers.getDeptId(), deptIdStr)
                        .header(headers.getIsAdmin(), isAdminStr)
                        .header(headers.getDataScope(), dataScopeStr)
                        .header(headers.getSignature(), signature)
                        .header(headers.getTimestamp(), String.valueOf(timestamp))
                        .build();

        log.debug(
                "网关鉴权通过: userId={}, username={}, path={}, traceId={}",
                userId,
                username,
                path,
                traceId);

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        // 在限流过滤器之后执行
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    /** 判断是否为白名单路径 */
    private boolean isWhiteList(String path) {

        List<String> whiteList = securityProperties.getWhiteList();
        if (whiteList == null || whiteList.isEmpty()) {
            return false;
        }
        for (String pattern : whiteList) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    /** 从请求头提取 Token (仅支持 Authorization Header) */
    private String extractToken(ServerHttpRequest request) {

        String authHeader =
                request.getHeaders().getFirst(securityProperties.getHeaders().getAuthorization());
        if (StringUtils.hasText(authHeader)) {
            // 兼容带 Bearer 前缀和不带前缀的情况
            if (authHeader.startsWith("Bearer ")) {
                return authHeader.substring(7);
            }
            return authHeader;
        }
        // 安全修复：不再支持 URL 参数传递 token，防止 Token 泄露在日志/浏览器历史中
        return null;
    }

    /** 解析 JWT Token */
    private Claims parseToken(String token) {

        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }

    /** 添加 Trace ID 并放行（白名单路径） */
    private Mono<Void> addTraceIdAndForward(ServerWebExchange exchange, GatewayFilterChain chain) {

        String traceId = IdGenerator.nextIdStr();
        ServerHttpRequest mutatedRequest =
                exchange.getRequest()
                        .mutate()
                        .header(securityProperties.getHeaders().getTraceId(), traceId)
                        .build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    /** 返回 401 未授权响应 */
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
