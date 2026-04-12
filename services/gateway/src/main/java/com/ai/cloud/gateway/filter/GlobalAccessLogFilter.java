package com.ai.cloud.gateway.filter;

import java.net.InetSocketAddress;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * 全局访问日志过滤器 记录每个请求的 TraceId、URI、耗时、IP 等信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
public class GlobalAccessLogFilter implements GlobalFilter, Ordered {

    private static final String START_TIME = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        String method = request.getMethodValue();
        String ip = getIp(request);
        String traceId = request.getHeaders().getFirst("X-Trace-Id");

        // 记录开始时间
        exchange.getAttributes().put(START_TIME, System.currentTimeMillis());

        return chain.filter(exchange)
                .then(
                        Mono.fromRunnable(
                                () -> {
                                    Long startTime = exchange.getAttribute(START_TIME);
                                    if (startTime != null) {
                                        long duration = System.currentTimeMillis() - startTime;
                                        int status =
                                                exchange.getResponse().getStatusCode() != null
                                                        ? exchange.getResponse()
                                                                .getStatusCode()
                                                                .value()
                                                        : 0;

                                        // 排除健康检查和静态资源日志
                                        if (!path.contains("/actuator")
                                                && !path.contains("/favicon")) {
                                            log.info(
                                                    "AccessLog | TraceId: {} | {} {} | IP: {} |"
                                                            + " Status: {} | Time: {}ms",
                                                    traceId,
                                                    method,
                                                    path,
                                                    ip,
                                                    status,
                                                    duration);
                                        }
                                    }
                                }));
    }

    @Override
    public int getOrder() {
        // 在 AuthFilter 之前执行，确保所有请求都被记录
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    /** 获取客户端真实 IP */
    private String getIp(ServerHttpRequest request) {
        HttpHeaders headers = request.getHeaders();
        String ip = headers.getFirst("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = headers.getFirst("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            InetSocketAddress address = request.getRemoteAddress();
            ip = address != null ? address.getAddress().getHostAddress() : "127.0.0.1";
        }
        return ip;
    }
}
