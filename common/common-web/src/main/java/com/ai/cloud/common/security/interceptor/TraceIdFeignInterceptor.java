package com.ai.cloud.common.security.interceptor;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.security.util.UserContextHolder;

import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 * Feign 上下文透传拦截器 负责将当前线程的 traceId 和用户信息提取并放入下游请求的 Header 中，实现微服务间链路追踪和用户身份传递
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Component
public class TraceIdFeignInterceptor implements RequestInterceptor {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String MDC_TRACE_ID = "traceId";

    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USERNAME = "X-Username";
    private static final String HEADER_DEPT_ID = "X-Dept-Id";
    private static final String HEADER_IS_ADMIN = "X-Is-Admin";

    @Override
    public void apply(RequestTemplate template) {
        // 透传 TraceId
        String traceId = MDC.get(MDC_TRACE_ID);
        if (StringUtils.hasText(traceId)) {
            template.header(TRACE_ID_HEADER, traceId);
        }

        // 透传用户信息
        UserInfo userInfo = UserContextHolder.getUserInfo();
        if (userInfo != null) {
            template.header(HEADER_USER_ID, String.valueOf(userInfo.getId()));
            template.header(HEADER_USERNAME, userInfo.getUsername());

            if (userInfo.getDeptId() != null) {
                template.header(HEADER_DEPT_ID, String.valueOf(userInfo.getDeptId()));
            }

            template.header(
                    HEADER_IS_ADMIN,
                    Boolean.TRUE.equals(userInfo.getIsAdmin()) ? "true" : "false");
        }
    }
}
