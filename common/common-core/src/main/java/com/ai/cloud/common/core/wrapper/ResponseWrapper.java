package com.ai.cloud.common.core.wrapper;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.ai.cloud.common.core.response.EnhancedResult;

/** 响应体包装器 将所有API响应包装为统一的格式 */
@ControllerAdvice(basePackages = "com.ai.cloud")
public class ResponseWrapper implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(
            MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 支持所有返回类型，但排除已经包装好的EnhancedResult类型
        return !returnType.getParameterType().equals(EnhancedResult.class);
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {

        // 如果已经是EnhancedResult类型，则直接返回
        if (body instanceof EnhancedResult) {
            return body;
        }

        // 如果是String类型，需要特殊处理，因为StringHttpMessageConverter的特殊性
        if (returnType.getParameterType() == String.class) {
            // 返回包装后的JSON字符串
            EnhancedResult<Object> wrappedResult = EnhancedResult.success(body);
            return wrappedResult;
        }

        // 包装其他类型的响应
        return EnhancedResult.success(body);
    }
}
