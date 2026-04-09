package com.ai.cloud.common.core.filter;

import java.io.IOException;
import java.util.UUID;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.common.core.util.TraceIdUtil;

/** 请求追踪过滤器. 为每个请求分配唯一的追踪ID，便于日志追踪和问题定位 */
@Component
public class TraceIdFilter implements Filter {

    @Override
    public void doFilter(
            final ServletRequest request, final ServletResponse response, final FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 从请求头获取追踪ID，如果不存在则生成新的
        String traceId = httpRequest.getHeader("X-Trace-Id");
        if (traceId == null || traceId.trim().isEmpty()) {
            traceId = generateTraceId();
        }

        // 设置到ThreadLocal中，便于后续使用
        TraceIdUtil.setTraceId(traceId);

        // 添加到响应头，返回给客户端
        httpResponse.setHeader("X-Trace-Id", traceId);

        try {
            chain.doFilter(request, response);
        } finally {
            // 清理ThreadLocal，防止内存泄漏
            TraceIdUtil.clearTraceId();
        }
    }

    /**
     * 生成追踪ID.
     *
     * @return 追踪ID
     */
    private String generateTraceId() {
        // 生成一个简短的UUID作为追踪ID
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, Constants.TRACE_ID_LENGTH);
    }
}
