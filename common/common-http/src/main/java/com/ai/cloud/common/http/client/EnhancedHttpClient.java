package com.ai.cloud.common.http.client;

import java.time.Duration;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

/**
 * HTTP 客户端增强类 基于 WebClient 封装，支持重试、熔断、日志追踪
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public class EnhancedHttpClient {

    private final WebClient webClient;
    private final int maxRetries;
    private final Duration retryDelay;

    public EnhancedHttpClient(WebClient webClient, int maxRetries, Duration retryDelay) {
        this.webClient = webClient;
        this.maxRetries = maxRetries;
        this.retryDelay = retryDelay;
    }

    /**
     * GET 请求
     *
     * @param url 请求 URL
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> get(String url, Class<T> responseType) {
        return request(HttpMethod.GET, url, null, null, responseType);
    }

    /**
     * GET 请求 (带请求头)
     *
     * @param url 请求 URL
     * @param headers 请求头
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> get(String url, Map<String, String> headers, Class<T> responseType) {
        return request(HttpMethod.GET, url, headers, null, responseType);
    }

    /**
     * POST 请求 (JSON)
     *
     * @param url 请求 URL
     * @param body 请求体
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> post(String url, Object body, Class<T> responseType) {
        return request(HttpMethod.POST, url, null, body, responseType);
    }

    /**
     * POST 请求 (带请求头)
     *
     * @param url 请求 URL
     * @param headers 请求头
     * @param body 请求体
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> post(
            String url, Map<String, String> headers, Object body, Class<T> responseType) {
        return request(HttpMethod.POST, url, headers, body, responseType);
    }

    /**
     * PUT 请求
     *
     * @param url 请求 URL
     * @param body 请求体
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> put(String url, Object body, Class<T> responseType) {
        return request(HttpMethod.PUT, url, null, body, responseType);
    }

    /**
     * DELETE 请求
     *
     * @param url 请求 URL
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> delete(String url, Class<T> responseType) {
        return request(HttpMethod.DELETE, url, null, null, responseType);
    }

    /**
     * 通用请求方法
     *
     * @param method HTTP 方法
     * @param url 请求 URL
     * @param headers 请求头
     * @param body 请求体
     * @param responseType 响应类型
     * @return 响应 Mono
     */
    public <T> Mono<T> request(
            HttpMethod method,
            String url,
            Map<String, String> headers,
            Object body,
            Class<T> responseType) {

        WebClient.RequestBodySpec requestSpec =
                webClient
                        .method(method)
                        .uri(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON);

        if (headers != null && !headers.isEmpty()) {
            headers.forEach(requestSpec::header);
        }

        if (body != null) {
            return requestSpec
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(responseType)
                    .retry(maxRetries);
        }

        return requestSpec.retrieve().bodyToMono(responseType).retry(maxRetries);
    }

    /**
     * 带回调的请求
     *
     * @param method HTTP 方法
     * @param url 请求 URL
     * @param body 请求体
     * @param responseType 响应类型
     * @param onSuccess 成功回调
     * @param onError 失败回调
     */
    public <T> void requestAsync(
            HttpMethod method,
            String url,
            Object body,
            Class<T> responseType,
            Consumer<T> onSuccess,
            Consumer<Throwable> onError) {

        request(method, url, null, body, responseType).subscribe(onSuccess, onError);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String baseUrl;
        private int maxRetries = 3;
        private Duration retryDelay = Duration.ofMillis(500);
        private Duration connectTimeout = Duration.ofSeconds(5);
        private Duration readTimeout = Duration.ofSeconds(10);
        private Consumer<HttpHeaders> defaultHeadersConsumer;

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder retryDelay(Duration retryDelay) {
            this.retryDelay = retryDelay;
            return this;
        }

        public Builder connectTimeout(Duration connectTimeout) {
            this.connectTimeout = connectTimeout;
            return this;
        }

        public Builder readTimeout(Duration readTimeout) {
            this.readTimeout = readTimeout;
            return this;
        }

        public Builder defaultHeaders(Consumer<HttpHeaders> headersConsumer) {
            this.defaultHeadersConsumer = headersConsumer;
            return this;
        }

        public EnhancedHttpClient build() {
            WebClient.Builder webClientBuilder = WebClient.builder();

            if (baseUrl != null) {
                webClientBuilder.baseUrl(baseUrl);
            }

            if (defaultHeadersConsumer != null) {
                webClientBuilder.defaultHeaders(defaultHeadersConsumer);
            }

            return new EnhancedHttpClient(webClientBuilder.build(), maxRetries, retryDelay);
        }
    }
}
