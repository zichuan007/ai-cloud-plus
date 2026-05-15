package com.ai.cloud.common.security.handler;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.ai.cloud.common.core.response.EnhancedResult;

import lombok.extern.slf4j.Slf4j;

/** 自定义访问拒绝处理器 当已认证但无权限的用户尝试访问受保护资源时触发 */
@Component
@Slf4j
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public AccessDeniedHandlerImpl() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException {

        // 设置响应状态和内容类型
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // 构建错误响应
        EnhancedResult<String> result = EnhancedResult.error(403, "访问被拒绝：您没有权限执行此操作");

        // 写入响应体
        response.getWriter().write(objectMapper.writeValueAsString(result));

        log.warn(
                "已认证用户访问被拒绝 - URI: {}, Remote Address: {}, 权限不足原因: {}",
                request.getRequestURI(),
                request.getRemoteAddr(),
                accessDeniedException.getMessage());
    }
}
