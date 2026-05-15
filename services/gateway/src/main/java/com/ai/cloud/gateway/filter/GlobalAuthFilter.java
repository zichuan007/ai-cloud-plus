package com.ai.cloud.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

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
import com.ai.cloud.common.util.GatewaySignatureUtil;
import com.ai.cloud.gateway.config.GatewaySecurityProperties;

import cn.hutool.crypto.SecureUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * 网关统一鉴权过滤器 (V2.0 优化版) 在网关层统一解析 JWT Token，提取用户信息并通过 Header 透传给下游服务 下游服务无需重复解析 JWT，直接从 Header 获取用户信息
 *
 * <p>优化点:
 *
 * <ul>
 *   <li>增加鉴权性能监控 (成功/失败/耗时统计)
 *   <li>增加详细的安全审计日志
 *   <li>优化黑名单检查逻辑，减少 Redis 查询次数
 *   <li>增加异常分类处理，便于问题排查
 * </ul>
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-20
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

    @javax.annotation.PostConstruct
    public void validateJwtSecret() {
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 64) {
            throw new IllegalStateException("JWT Secret 未配置或长度不足（HS512 需 >= 64 字节），请配置 jwt.secret");
        }
    }

    // 监控指标
    private final AtomicLong authSuccessCount = new AtomicLong(0);
    private final AtomicLong authFailCount = new AtomicLong(0);
    private final AtomicLong totalAuthTimeMs = new AtomicLong(0);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // 1. 白名单路径直接放行
        if (isWhiteList(path)) {
            return addTraceIdAndForward(exchange, chain);
        }

        // 2. 获取并验证 Token
        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            authFailCount.incrementAndGet();
            logSecurityWarn("未提供认证令牌: path={}, ip={}", path, getClientIp(request));
            return unauthorizedResponse(exchange, "未提供认证令牌");
        }

        // 3. 解析 Token
        try {
            Claims claims = parseToken(token);
            if (claims == null) {
                authFailCount.incrementAndGet();
                logSecurityWarn("Token 解析失败: path={}, ip={}", path, getClientIp(request));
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
                                    authFailCount.incrementAndGet();
                                    logSecurityWarn(
                                            "Token 已在黑名单中: userId={}, path={}, ip={}",
                                            userIdFromClaims,
                                            path,
                                            getClientIp(request));
                                    return unauthorizedResponse(exchange, "认证令牌已失效，请重新登录");
                                }
                                // 检查用户级别黑名单
                                return redisTemplate
                                        .hasKey(userBlacklistKey)
                                        .flatMap(
                                                isUserBlacklisted -> {
                                                    if (Boolean.TRUE.equals(isUserBlacklisted)) {
                                                        authFailCount.incrementAndGet();
                                                        logSecurityWarn(
                                                                "用户已被临时拉黑: userId={}, path={},"
                                                                        + " ip={}",
                                                                userIdFromClaims,
                                                                path,
                                                                getClientIp(request));
                                                        return unauthorizedResponse(
                                                                exchange, "认证令牌已失效，请重新登录");
                                                    }
                                                    return processTokenAndForward(
                                                            exchange, chain, request, claims, token,
                                                            path, startTime);
                                                });
                            });

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            authFailCount.incrementAndGet();
            log.debug("Token 已过期: path={}", path);
            return unauthorizedResponse(exchange, "认证令牌已过期");
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            authFailCount.incrementAndGet();
            logSecurityWarn("Token 格式错误: path={}, ip={}", path, getClientIp(request));
            return unauthorizedResponse(exchange, "认证令牌格式错误");
        } catch (io.jsonwebtoken.security.SignatureException e) {
            authFailCount.incrementAndGet();
            logSecurityWarn("Token 签名验证失败: path={}, ip={}", path, getClientIp(request));
            return unauthorizedResponse(exchange, "认证令牌签名无效");
        } catch (Exception e) {
            authFailCount.incrementAndGet();
            log.error("网关鉴权异常: path={}, error={}", path, e.getMessage());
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
            String path,
            long startTime) {

        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        Long deptId = claims.get("deptId", Long.class);
        Boolean isAdmin = claims.get("isAdmin", Boolean.class);
        Integer dataScope = claims.get("dataScope", Integer.class);
        String roles = claims.get("roles", String.class);

        if (userId == null) {
            authFailCount.incrementAndGet();
            return unauthorizedResponse(exchange, "认证令牌格式错误");
        }

        // 5. 生成 Trace ID
        String traceId = IdGenerator.nextIdStr();

        // 6. 生成网关签名（防止伪造 Header）
        long timestamp = System.currentTimeMillis();
        String userIdStr = String.valueOf(userId);
        String signature =
                GatewaySignatureUtil.generateSignature(
                        userIdStr, username, timestamp, securityProperties.getSignSecret());

        // 7. 将用户信息注入 Header 透传给下游
        GatewaySecurityProperties.Headers headers = securityProperties.getHeaders();
        String isAdminStr = (isAdmin != null && isAdmin) ? "true" : "false";
        String deptIdStr = (deptId != null) ? String.valueOf(deptId) : "";
        String dataScopeStr = (dataScope != null) ? String.valueOf(dataScope) : "";

        String rolesStr = (roles != null) ? roles : "";

        ServerHttpRequest mutatedRequest =
                request.mutate()
                        .headers(
                                h -> {
                                    h.remove(headers.getUserId());
                                    h.remove(headers.getUsername());
                                    h.remove(headers.getDeptId());
                                    h.remove(headers.getIsAdmin());
                                    h.remove(headers.getDataScope());
                                    h.remove(headers.getRoles());
                                    h.remove(headers.getSignature());
                                    h.remove(headers.getTimestamp());
                                    h.remove(headers.getAuthorization());
                                })
                        .header(headers.getUserId(), userIdStr)
                        .header(headers.getUsername(), username)
                        .header(headers.getTraceId(), traceId)
                        .header(headers.getDeptId(), deptIdStr)
                        .header(headers.getIsAdmin(), isAdminStr)
                        .header(headers.getDataScope(), dataScopeStr)
                        .header(headers.getRoles(), rolesStr)
                        .header(headers.getSignature(), signature)
                        .header(headers.getTimestamp(), String.valueOf(timestamp))
                        .build();

        // 记录成功鉴权日志
        authSuccessCount.incrementAndGet();
        long elapsed = System.currentTimeMillis() - startTime;
        totalAuthTimeMs.addAndGet(elapsed);

        if (elapsed > 100) {
            log.warn("网关鉴权耗时较长: {}ms, userId={}, path={}", elapsed, userId, path);
        } else {
            log.debug(
                    "网关鉴权通过: userId={}, username={}, path={}, traceId={}, cost={}ms",
                    userId,
                    username,
                    path,
                    traceId,
                    elapsed);
        }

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

    /** 添加 Trace ID 并放行（白名单路径），同时清理安全 Header 防止伪造 */
    private Mono<Void> addTraceIdAndForward(ServerWebExchange exchange, GatewayFilterChain chain) {

        String traceId = IdGenerator.nextIdStr();
        GatewaySecurityProperties.Headers headers = securityProperties.getHeaders();
        ServerHttpRequest mutatedRequest =
                exchange.getRequest()
                        .mutate()
                        .header(headers.getTraceId(), traceId)
                        .headers(
                                h -> {
                                    h.remove(headers.getUserId());
                                    h.remove(headers.getUsername());
                                    h.remove(headers.getDeptId());
                                    h.remove(headers.getIsAdmin());
                                    h.remove(headers.getDataScope());
                                    h.remove(headers.getRoles());
                                    h.remove(headers.getSignature());
                                    h.remove(headers.getTimestamp());
                                    h.remove(headers.getAuthorization());
                                })
                        .build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    /** 返回 401 未授权响应 */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        return com.ai.cloud.gateway.util.GatewayResponseUtil.errorResponse(
                exchange, HttpStatus.UNAUTHORIZED, message);
    }

    /** 获取客户端 IP 地址 */
    private String getClientIp(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddress() != null
                ? request.getRemoteAddress().getAddress().getHostAddress()
                : "unknown";
    }

    /** 记录安全警告日志 */
    private void logSecurityWarn(String format, Object... args) {
        log.warn("[SECURITY] " + format, args);
    }

    /**
     * 获取鉴权统计信息 (用于健康检查/监控)。
     *
     * @return 统计信息字符串
     */
    public String getAuthStats() {
        long success = authSuccessCount.get();
        long fail = authFailCount.get();
        long total = success + fail;
        long avgTime = total > 0 ? totalAuthTimeMs.get() / total : 0;
        return String.format(
                "Auth Stats: total=%d, success=%d, fail=%d, avgTime=%dms",
                total, success, fail, avgTime);
    }
}
