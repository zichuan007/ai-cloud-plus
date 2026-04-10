package com.ai.cloud.common.http.interceptor;

import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import reactor.core.publisher.Mono;

/**
 * WebClient 日志追踪拦截器 自动注入 TraceId，记录请求日志
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class TraceLoggingFilter implements ExchangeFilterFunction {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        String traceId = generateTraceId();

        ClientRequest mutatedRequest =
                ClientRequest.from(request)
                        .header(TRACE_ID_HEADER, traceId)
                        .headers(headers -> logRequest(request, headers, traceId))
                        .build();

        return next.exchange(mutatedRequest)
                .doOnNext(response -> logResponse(response, traceId))
                .doOnError(error -> logError(error, traceId));
    }

    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private void logRequest(ClientRequest request, HttpHeaders headers, String traceId) {
        System.out.println(
                String.format(
                        "[HTTP-CLIENT] TraceId=%s, Method=%s, URL=%s",
                        traceId, request.method(), request.url()));
    }

    private void logResponse(ClientResponse response, String traceId) {
        System.out.println(
                String.format(
                        "[HTTP-CLIENT] TraceId=%s, Status=%s", traceId, response.statusCode()));
    }

    private void logError(Throwable error, String traceId) {
        System.err.println(
                String.format("[HTTP-CLIENT] TraceId=%s, Error=%s", traceId, error.getMessage()));
    }
}
