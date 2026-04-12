package com.ai.cloud.common.security.handler;

import java.util.stream.Collectors;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.common.core.response.EnhancedResult;

import lombok.extern.slf4j.Slf4j;

/** 全局异常处理器 统一处理微服务中的各种异常 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /** 处理业务异常 */
    @ExceptionHandler(BusinessException.class)
    public EnhancedResult<Void> handleBusinessException(BusinessException e) {

        log.error("业务异常: {}", e.getMessage(), e);
        return EnhancedResult.error(e.getCode(), e.getMessage());
    }

    /** 处理参数验证异常（Spring Validation） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public EnhancedResult<String> handleValidationException(MethodArgumentNotValidException e) {

        log.error("参数验证异常: {}", e.getMessage(), e);
        String message =
                e.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .collect(Collectors.joining(", "));
        return EnhancedResult.error(
                HttpStatus.BAD_REQUEST.value(), message.isEmpty() ? "参数验证失败" : message);
    }

    /** 处理绑定异常 */
    @ExceptionHandler(BindException.class)
    public EnhancedResult<String> handleBindException(BindException e) {

        log.error("绑定异常: {}", e.getMessage(), e);
        String message =
                e.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .collect(Collectors.joining(", "));
        return EnhancedResult.error(
                HttpStatus.BAD_REQUEST.value(), message.isEmpty() ? "参数绑定失败" : message);
    }

    /** 处理约束违反异常（JSR-303） */
    @ExceptionHandler(ConstraintViolationException.class)
    public EnhancedResult<String> handleConstraintViolationException(
            ConstraintViolationException e) {

        log.error("约束违反异常: {}", e.getMessage(), e);
        String message =
                e.getConstraintViolations().stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining(", "));
        return EnhancedResult.error(
                HttpStatus.BAD_REQUEST.value(), message.isEmpty() ? "参数约束违反" : message);
    }

    /** 处理运行时异常 */
    @ExceptionHandler(RuntimeException.class)
    public EnhancedResult<String> handleRuntimeException(RuntimeException e) {

        log.error("运行时异常: {}", e.getMessage(), e);
        return EnhancedResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部错误");
    }

    /** 处理一般异常 */
    @ExceptionHandler(Exception.class)
    public EnhancedResult<String> handleException(Exception e) {

        log.error("系统异常: {}", e.getMessage(), e);
        return EnhancedResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部错误");
    }
}
