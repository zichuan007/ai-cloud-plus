package com.ai.cloud.common.core.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

import brave.Span;
import brave.Tracer;
import brave.http.HttpTracing;
import brave.propagation.CurrentTraceContext;

/** 分布式链路追踪过滤器 用于追踪进入的 HTTP 请求 */
public class TracingFilter extends OncePerRequestFilter {

    private final HttpTracing httpTracing;
    private final Tracer tracer;
    private final CurrentTraceContext currentTraceContext;

    public TracingFilter(HttpTracing httpTracing) {
        this.httpTracing = httpTracing;
        this.tracer = httpTracing.tracing().tracer();
        this.currentTraceContext = httpTracing.tracing().currentTraceContext();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 创建新的 Span 来追踪这个请求
        Span span =
                tracer.nextSpan().name(request.getMethod() + " " + request.getRequestURI()).start();

        // 在当前线程上下文中设置追踪信息
        CurrentTraceContext.Scope scope = currentTraceContext.newScope(span.context());

        try (CurrentTraceContext.Scope ws = scope) {
            // 在 Span 中记录重要信息
            span.tag("http.method", request.getMethod());
            span.tag("http.url", request.getRequestURI());
            span.tag("http.user_agent", request.getHeader("User-Agent"));
            span.tag("http.client_ip", getClientIpAddress(request));

            // 在响应中添加追踪 ID
            response.setHeader("X-B3-TraceId", span.context().traceIdString());

            // 继续执行过滤器链
            filterChain.doFilter(request, response);

            // 根据响应状态标记成功或失败
            span.tag("http.status_code", String.valueOf(response.getStatus()));

            if (response.getStatus() >= 400) {
                span.tag("error", "true");
            }
        } catch (Exception e) {
            // 发生异常时标记错误
            span.tag("error", "true");
            span.tag("error.message", e.getMessage());
            throw e;
        } finally {
            // 结束 Span
            span.finish();
        }
    }

    /** 获取客户端真实 IP 地址（考虑反向代理） */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}
