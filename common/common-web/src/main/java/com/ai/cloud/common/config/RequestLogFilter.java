package com.ai.cloud.common.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * 请求日志过滤器 记录所有HTTP请求和响应的详细信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@SuppressWarnings("'all")
@Slf4j
@Component
public class RequestLogFilter extends OncePerRequestFilter {

    @Value("${app.log.max-body-length:1000}")
    private int maxBodyLength;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (isExcluded(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        long startTime = System.currentTimeMillis();
        String requestId = generateRequestId();
        String uri = request.getRequestURI();
        String method = request.getMethod();

        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        logRequest(request, requestId, uri, method);

        try {
            filterChain.doFilter(request, responseWrapper);
        } finally {
            logResponse(responseWrapper, requestId, uri, method, startTime);
            responseWrapper.copyBodyToResponse();
        }
    }

    private void logRequest(
            HttpServletRequest request, String requestId, String uri, String method) {

        StringBuilder sb = new StringBuilder();
        sb.append("\n=============== Request Start ================\n");
        sb.append("RequestId: ").append(requestId).append("\n");
        sb.append("Method: ").append(method).append("\n");
        sb.append("URI: ").append(uri).append("\n");

        java.util.Map<String, String[]> parameterMap = request.getParameterMap();
        if (!parameterMap.isEmpty()) {
            sb.append("Parameters: ");
            try {
                sb.append(objectMapper.writeValueAsString(parameterMap));
            } catch (JsonProcessingException e) {
                sb.append(parameterMap);
            }
            sb.append("\n");
        }

        sb.append("Headers: {");
        List<String> headers = getHeaders(request);
        sb.append(String.join(", ", headers));
        sb.append("}\n");

        sb.append("ClientIP: ").append(getClientIp(request)).append("\n");

        log.info(sb.toString());
    }

    private void logResponse(
            ContentCachingResponseWrapper response,
            String requestId,
            String uri,
            String method,
            long startTime) {

        long costTime = System.currentTimeMillis() - startTime;

        StringBuilder sb = new StringBuilder();
        sb.append("\n=============== Request End ================\n");
        sb.append("RequestId: ").append(requestId).append("\n");
        sb.append("Method: ").append(method).append("\n");
        sb.append("URI: ").append(uri).append("\n");
        sb.append("Status: ").append(response.getStatus()).append("\n");
        sb.append("CostTime: ").append(costTime).append("ms\n");

        byte[] content = response.getContentAsByteArray();
        if (content.length > 0) {
            String responseBody = new String(content, StandardCharsets.UTF_8);
            if (responseBody.length() > maxBodyLength) {
                responseBody = responseBody.substring(0, maxBodyLength) + "...[truncated]";
            }
            sb.append("Response: ").append(responseBody).append("\n");
        }

        log.info(sb.toString());
    }

    private boolean isExcluded(HttpServletRequest request) {

        String uri = request.getRequestURI();
        if (uri.startsWith("/actuator")) {
            return true;
        }

        if (uri.equals("/auth/login")
                || uri.equals("/auth/register")
                || uri.equals("/auth/refresh")
                || uri.equals("/auth/logout")) {
            return true;
        }

        return false;
    }

    private List<String> getHeaders(HttpServletRequest request) {

        List<String> headers = new ArrayList<>();
        String contentType = request.getContentType();
        String userAgent = request.getHeader("User-Agent");

        headers.add("Content-Type: " + (contentType != null ? contentType : "null"));
        headers.add("User-Agent: " + (userAgent != null ? userAgent : "null"));
        return headers;
    }

    private String getClientIp(HttpServletRequest request) {

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String generateRequestId() {

        return System.currentTimeMillis() + "-" + (int) (Math.random() * 10000);
    }
}
