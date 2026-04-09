package com.ai.cloud.common.core.config;

import java.util.Collections;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.core.filter.TracingFilter;

import brave.CurrentSpanCustomizer;
import brave.SpanCustomizer;
import brave.Tracing;
import brave.http.HttpTracing;
import brave.propagation.B3Propagation;
import brave.propagation.ExtraFieldPropagation;
import zipkin2.Span;
import zipkin2.reporter.Reporter;

/**
 * 分布式链路追踪配置 配置 Brave Tracing 以实现服务间的调用链追踪
 */
@Configuration
public class TraceConfig {

    /**
     * 配置 Tracing 实例
     */
    @Bean
    public Tracing tracing() {

        return Tracing.newBuilder()
                .localServiceName("ai-cloud-plus") // 服务名
                .propagationFactory(
                        ExtraFieldPropagation.newFactory(
                                B3Propagation.FACTORY, "userId", "sessionId")) // 传递额外字段
                .spanReporter(spanReporter()) // 上报 Span 数据
                .build();
    }

    /**
     * Span 上报器，可以配置上报到 Zipkin 等 APM 系统
     */
    @Bean
    public Reporter<Span> spanReporter() {
        // 在实际部署中，这里应该配置真实的 Zipkin 服务器地址
        // return
        // AsyncReporter.create(URLConnectionSender.create("http://localhost:9411/api/v2/spans"));
        return new LoggingReporter(); // 临时实现，仅用于日志输出
    }

    /**
     * HTTP 调用追踪配置
     */
    @Bean
    public HttpTracing httpTracing(Tracing tracing) {

        return HttpTracing.create(tracing);
    }

    /**
     * 创建追踪过滤器
     */
    @Bean
    public FilterRegistrationBean<TracingFilter> tracingFilter(HttpTracing httpTracing) {

        FilterRegistrationBean<TracingFilter> filterRegistrationBean =
                new FilterRegistrationBean<>(new TracingFilter(httpTracing));
        filterRegistrationBean.setUrlPatterns(Collections.singletonList("/*"));
        filterRegistrationBean.setName("tracingFilter");
        filterRegistrationBean.setOrder(1);
        return filterRegistrationBean;
    }

    /**
     * Span 定制器，用于添加自定义标签
     */
    @Bean
    public SpanCustomizer spanCustomizer(Tracing tracing) {

        return CurrentSpanCustomizer.create(tracing);
    }

    /**
     * 日志上报器 - 临时实现，实际部署时应替换成真正的 APM 系统
     */
    private static class LoggingReporter implements Reporter<Span> {

        @Override
        public void report(Span span) {
            // 实际项目中，这里应该将 Span 数据发送到 APM 系统，如 Zipkin
            System.out.println("Reporting span: " + span);
        }

    }

}
