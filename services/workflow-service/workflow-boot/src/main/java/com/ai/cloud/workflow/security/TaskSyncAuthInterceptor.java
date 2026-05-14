package com.ai.cloud.workflow.security;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.codec.digest.HmacUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.ai.cloud.workflow.common.exception.WorkflowException;
import com.ai.cloud.workflow.dao.entity.WfAppRegistry;
import com.ai.cloud.workflow.dao.mapper.WfAppRegistryMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 待办同步安全拦截器 负责签名验签、防重放攻击、应用状态检查
 *
 * @author libin
 * @version V2.1.0
 * @since 2026-05-04
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskSyncAuthInterceptor implements HandlerInterceptor {

    private final WfAppRegistryMapper appRegistryMapper;

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler) {
        String appCode = request.getHeader("X-App-Code");
        String signature = request.getHeader("X-Signature");
        String timestamp = request.getHeader("X-Timestamp");

        if (StringUtils.isAnyBlank(appCode, signature, timestamp)) {
            throw new WorkflowException(
                    "Missing auth headers: X-App-Code, X-Signature, X-Timestamp");
        }

        // 1. 防重放攻击 (5 分钟窗口)
        try {
            long reqTime = Long.parseLong(timestamp);
            if (Math.abs(System.currentTimeMillis() - reqTime) > 300000) {
                throw new WorkflowException("Request expired");
            }
        } catch (NumberFormatException e) {
            throw new WorkflowException("Invalid timestamp format");
        }

        // 2. 获取应用密钥
        LambdaQueryWrapper<WfAppRegistry> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WfAppRegistry::getAppCode, appCode).eq(WfAppRegistry::getDeleteFlag, 0);
        WfAppRegistry app = appRegistryMapper.selectOne(queryWrapper);
        if (app == null || !"ENABLED".equals(app.getStatus())) {
            throw new WorkflowException("App unauthorized or disabled: " + appCode);
        }

        // 3. 验签 (HMAC-SHA256: appCode + timestamp + body)
        String body = getRequestBody(request);
        String expected = HmacUtils.hmacSha256Hex(app.getAppSecret(), appCode + timestamp + body);
        if (!expected.equals(signature)) {
            throw new WorkflowException("Invalid signature");
        }

        return true;
    }

    private String getRequestBody(HttpServletRequest request) {
        if (request instanceof ContentCachingRequestWrapper) {
            byte[] content = ((ContentCachingRequestWrapper) request).getContentAsByteArray();
            return new String(content);
        }
        return "";
    }
}
