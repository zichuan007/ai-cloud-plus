package com.ai.cloud.gateway.handler;

import java.net.ConnectException;

import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

import com.ai.cloud.gateway.util.GatewayResponseUtil;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * 网关全局异常处理器 兜底处理所有 Filter 未捕获的异常，确保返回统一 JSON 格式
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@Slf4j
@Component
@Order(-1)
public class GatewayGlobalExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        if (ex instanceof ResponseStatusException) {
            ResponseStatusException rse = (ResponseStatusException) ex;
            HttpStatus status = rse.getStatus();
            String message = mapStatusMessage(status);
            log.warn("网关响应异常: status={}, path={}", status.value(), getPath(exchange));
            return GatewayResponseUtil.errorResponse(exchange, status, message);
        }

        if (ex instanceof ConnectException
                || ex.getClass().getName().contains("ConnectTimeoutException")) {
            log.error("下游服务不可达: path={}, error={}", getPath(exchange), ex.getMessage());
            return GatewayResponseUtil.errorResponse(
                    exchange, HttpStatus.SERVICE_UNAVAILABLE, "下游服务暂时不可用");
        }

        if (ex.getClass().getName().contains("TimeoutException")) {
            log.error("下游服务超时: path={}, error={}", getPath(exchange), ex.getMessage());
            return GatewayResponseUtil.errorResponse(
                    exchange, HttpStatus.GATEWAY_TIMEOUT, "服务请求超时");
        }

        log.error("网关未知异常: path={}", getPath(exchange), ex);
        return GatewayResponseUtil.errorResponse(
                exchange, HttpStatus.INTERNAL_SERVER_ERROR, "网关内部错误");
    }

    private String getPath(ServerWebExchange exchange) {
        return exchange.getRequest().getPath().value();
    }

    private String mapStatusMessage(HttpStatus status) {
        switch (status) {
            case NOT_FOUND:
                return "请求路径不存在";
            case SERVICE_UNAVAILABLE:
                return "服务暂时不可用";
            case TOO_MANY_REQUESTS:
                return "请求过于频繁，请稍后重试";
            case GATEWAY_TIMEOUT:
                return "服务请求超时";
            default:
                return status.getReasonPhrase();
        }
    }
}
