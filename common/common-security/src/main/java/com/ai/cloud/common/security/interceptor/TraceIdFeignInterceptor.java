package com.ai.cloud.common.security.interceptor;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ai.cloud.common.core.entity.UserInfo;
import com.ai.cloud.common.security.util.UserContextHolder;
import com.ai.cloud.common.util.GatewaySignatureUtil;

import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 * Feign 上下文透传拦截器 负责将当前线程的 traceId、用户信息和网关签名透传到下游服务
 *
 * @author libin
 * @version V2.0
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
    private static final String HEADER_DATA_SCOPE = "X-Data-Scope";
    private static final String HEADER_ROLES = "X-Roles";
    private static final String HEADER_GATEWAY_SIGNATURE = "X-Gateway-Signature";
    private static final String HEADER_GATEWAY_TIMESTAMP = "X-Gateway-Timestamp";

    @Value("${gateway.security.sign-secret}")
    private String signSecret;

    @Override
    public void apply(RequestTemplate template) {
        // 透传 TraceId
        String traceId = MDC.get(MDC_TRACE_ID);
        if (StringUtils.hasText(traceId)) {
            template.header(TRACE_ID_HEADER, traceId);
        }

        // 透传用户信息并生成网关签名
        UserInfo userInfo = UserContextHolder.getUserInfo();
        if (userInfo != null) {
            String userId = String.valueOf(userInfo.getId());
            String username = userInfo.getUsername();

            template.header(HEADER_USER_ID, userId);
            template.header(HEADER_USERNAME, username);

            if (userInfo.getDeptId() != null) {
                template.header(HEADER_DEPT_ID, String.valueOf(userInfo.getDeptId()));
            }

            template.header(
                    HEADER_IS_ADMIN, Boolean.TRUE.equals(userInfo.getIsAdmin()) ? "true" : "false");

            if (userInfo.getDataScope() != null) {
                template.header(HEADER_DATA_SCOPE, String.valueOf(userInfo.getDataScope()));
            }
            if (userInfo.getRoleCodes() != null) {
                template.header(HEADER_ROLES, userInfo.getRoleCodes());
            }

            // 为内部服务间调用生成网关签名，确保下游 UserContextFilter 签名校验通过
            long timestamp = System.currentTimeMillis();
            String signature =
                    GatewaySignatureUtil.generateSignature(userId, username, timestamp, signSecret);
            template.header(HEADER_GATEWAY_SIGNATURE, signature);
            template.header(HEADER_GATEWAY_TIMESTAMP, String.valueOf(timestamp));
        }
    }
}
