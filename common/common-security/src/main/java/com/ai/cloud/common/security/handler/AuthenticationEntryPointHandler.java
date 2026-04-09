package com.ai.cloud.common.security.handler;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.ai.cloud.common.core.response.EnhancedResult;

import lombok.extern.slf4j.Slf4j;

/** 自定义认证入口点处理器 当未认证的用户尝试访问受保护资源时触发 */
@Component
@Slf4j
public class AuthenticationEntryPointHandler implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public AuthenticationEntryPointHandler() {
        this.objectMapper = new ObjectMapper();
        // 注册 Java 8 时间模块
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException {

        // 设置响应状态和内容类型
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // 构建错误响应
        EnhancedResult<String> result = EnhancedResult.error(401, "访问被拒绝：请先进行身份认证");

        // 写入响应体
        response.getWriter().write(objectMapper.writeValueAsString(result));

        log.warn(
                "未认证用户尝试访问受保护资源 - URI: {}, Remote Address: {}",
                request.getRequestURI(),
                request.getRemoteAddr());
    }
}
