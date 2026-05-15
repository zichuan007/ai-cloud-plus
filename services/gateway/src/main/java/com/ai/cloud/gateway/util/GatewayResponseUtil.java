package com.ai.cloud.gateway.util;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * 网关统一响应工具类 确保网关层错误响应与下游服务 EnhancedResult 格式一致
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
public final class GatewayResponseUtil {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private GatewayResponseUtil() {}

    /**
     * 构建统一格式的错误响应
     *
     * @param exchange ServerWebExchange
     * @param status HTTP 状态码
     * @param message 错误信息
     * @return Mono<Void>
     */
    public static Mono<Void> errorResponse(
            ServerWebExchange exchange, HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");
        String body =
                String.format(
                        "{\"code\":%d,\"message\":\"%s\",\"data\":null,"
                                + "\"timestamp\":\"%s\",\"requestId\":\"%s\",\"page\":null}",
                        status.value(),
                        message.replace("\"", "\\\""),
                        LocalDateTime.now().format(FORMATTER),
                        traceId != null ? traceId : "");

        return exchange.getResponse()
                .writeWith(
                        Mono.just(
                                exchange.getResponse()
                                        .bufferFactory()
                                        .wrap(body.getBytes(StandardCharsets.UTF_8))));
    }
}
