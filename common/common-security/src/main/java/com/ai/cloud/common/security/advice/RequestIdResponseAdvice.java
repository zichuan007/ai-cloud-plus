package com.ai.cloud.common.security.advice;

import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.ai.cloud.common.core.response.EnhancedResult;

/**
 * 统一注入 requestId 到 EnhancedResult 响应体中，取自 MDC traceId
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-14
 */
@RestControllerAdvice
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class RequestIdResponseAdvice implements ResponseBodyAdvice<Object> {

    private static final String MDC_TRACE_ID = "traceId";

    @Override
    public boolean supports(
            MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return EnhancedResult.class.isAssignableFrom(returnType.getParameterType());
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {
        if (body instanceof EnhancedResult) {
            EnhancedResult<?> result = (EnhancedResult<?>) body;
            if (result.getRequestId() == null) {
                result.setRequestId(MDC.get(MDC_TRACE_ID));
            }
        }
        return body;
    }
}
