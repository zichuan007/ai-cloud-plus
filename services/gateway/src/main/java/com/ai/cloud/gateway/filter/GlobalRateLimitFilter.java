package com.ai.cloud.gateway.filter;

import java.time.Duration;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.ai.cloud.common.id.snowflake.IdGenerator;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * 全局限流过滤器 基于 Redis 实现分布式限流
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Slf4j
@Component
public class GlobalRateLimitFilter implements GlobalFilter, Ordered {

    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;

    private static final String RATE_LIMIT_PREFIX = "gateway:rate:";
    private static final int DEFAULT_LIMIT = 100;
    private static final int DEFAULT_PERIOD = 60;

    public GlobalRateLimitFilter(ReactiveRedisTemplate<String, String> reactiveRedisTemplate) {
        this.reactiveRedisTemplate = reactiveRedisTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        String clientIp = getClientIp(request);
        String rateLimitKey = RATE_LIMIT_PREFIX + clientIp + ":" + path;

        return reactiveRedisTemplate
                .opsForValue()
                .increment(rateLimitKey)
                .flatMap(
                        currentCount -> {
                            if (currentCount != null && currentCount == 1) {
                                return reactiveRedisTemplate
                                        .expire(rateLimitKey, Duration.ofSeconds(DEFAULT_PERIOD))
                                        .then(Mono.just(currentCount));
                            }
                            return Mono.just(currentCount);
                        })
                .flatMap(
                        currentCount -> {
                            if (currentCount != null && currentCount > DEFAULT_LIMIT) {
                                log.warn(
                                        "请求限流触发: IP={}, Path={}, Count={}",
                                        clientIp,
                                        path,
                                        currentCount);
                                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                                exchange.getResponse()
                                        .getHeaders()
                                        .add("Content-Type", "application/json;charset=UTF-8");

                                String body = "{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}";
                                return exchange.getResponse()
                                        .writeWith(
                                                Mono.just(
                                                        exchange.getResponse()
                                                                .bufferFactory()
                                                                .wrap(body.getBytes())));
                            }

                            String traceId = IdGenerator.nextIdStr();
                            exchange.getRequest().mutate().header("X-Trace-Id", traceId).build();

                            return chain.filter(exchange);
                        });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("X-Real-IP");
        }

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip =
                    request.getRemoteAddress() != null
                            ? request.getRemoteAddress().getAddress().getHostAddress()
                            : "unknown";
        }

        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip != null ? ip : "unknown";
    }
}
