package com.ai.cloud.common.security.handler;

import java.util.stream.Collectors;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.core.exception.DataAccessException;
import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.security.exception.TokenAuthenticationException;

import lombok.extern.slf4j.Slf4j;

/**
 * 全局异常处理器 统一处理微服务中的各种异常，返回 ResponseEntity 设置正确的 HTTP 状态码
 *
 * @author libin
 * @version V2.0
 * @since 2026-04-12
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(TokenAuthenticationException.class)
    public ResponseEntity<EnhancedResult<Void>> handleTokenAuthenticationException(
            TokenAuthenticationException e) {
        log.warn("认证异常: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(EnhancedResult.error(HttpStatus.UNAUTHORIZED.value(), e.getMessage()));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<EnhancedResult<Void>> handleAccessDeniedException(
            org.springframework.security.access.AccessDeniedException e) {
        log.warn("权限不足: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(EnhancedResult.error(HttpStatus.FORBIDDEN.value(), "无权限"));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<EnhancedResult<Void>> handleDataAccessException(DataAccessException e) {
        log.error("数据访问异常: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        EnhancedResult.error(
                                HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<EnhancedResult<Void>> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
        HttpStatus status =
                e.getCode() >= 400 && e.getCode() < 600
                        ? HttpStatus.valueOf(e.getCode())
                        : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(EnhancedResult.error(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<EnhancedResult<String>> handleValidationException(
            MethodArgumentNotValidException e) {
        log.warn("参数验证异常: {}", e.getMessage());
        String message =
                e.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        EnhancedResult.error(
                                HttpStatus.BAD_REQUEST.value(),
                                message.isEmpty() ? "参数验证失败" : message));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<EnhancedResult<String>> handleBindException(BindException e) {
        log.warn("绑定异常: {}", e.getMessage());
        String message =
                e.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        EnhancedResult.error(
                                HttpStatus.BAD_REQUEST.value(),
                                message.isEmpty() ? "参数绑定失败" : message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<EnhancedResult<String>> handleConstraintViolationException(
            ConstraintViolationException e) {
        log.warn("约束违反异常: {}", e.getMessage());
        String message =
                e.getConstraintViolations().stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        EnhancedResult.error(
                                HttpStatus.BAD_REQUEST.value(),
                                message.isEmpty() ? "参数约束违反" : message));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<EnhancedResult<String>> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(EnhancedResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部错误"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<EnhancedResult<String>> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(EnhancedResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部错误"));
    }
}
