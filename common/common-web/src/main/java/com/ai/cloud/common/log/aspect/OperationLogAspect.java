package com.ai.cloud.common.log.aspect;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ai.cloud.common.data.kafka.KafkaConstants;
import com.ai.cloud.common.data.kafka.model.CloudEventMessage;
import com.ai.cloud.common.data.kafka.producer.CloudEventKafkaProducer;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.log.model.OperationLogRecord;
import com.ai.cloud.common.security.util.UserContextHolder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 操作日志切面 (Kafka 异步上报版)
 *
 * @author libin
 * @version V3.0
 * @since 2026-04-18
 */
@Aspect
@RequiredArgsConstructor
@Slf4j
public class OperationLogAspect {

    private final CloudEventKafkaProducer kafkaProducer;

    @Around("@annotation(com.ai.cloud.common.log.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLog = method.getAnnotation(OperationLog.class);

        OperationLogRecord record = new OperationLogRecord();
        record.setCreateTime(LocalDateTime.now());
        record.setModule(operationLog.module());
        record.setType(operationLog.type().getDescription());
        record.setDescription(operationLog.description());
        record.setMethod(method.getDeclaringClass().getName() + "." + method.getName());

        // 自动填充用户信息
        try {
            Object userInfo = UserContextHolder.getUserInfo();
            if (userInfo != null) {
                // 假设 UserInfo 有 getId() 和 getUsername() 方法
                record.setUserId(
                        String.valueOf(userInfo.getClass().getMethod("getId").invoke(userInfo)));
                record.setUsername(
                        String.valueOf(
                                userInfo.getClass().getMethod("getUsername").invoke(userInfo)));
            }
        } catch (Exception e) {
            // 忽略上下文获取失败的情况
        }

        // 自动填充 TraceId
        record.setTraceId(MDC.get("traceId"));

        HttpServletRequest request = getRequest();
        if (request != null) {
            record.setRequestMethod(request.getMethod());
            record.setRequestUrl(request.getRequestURI());
            record.setIp(getClientIp(request));
            record.setUserAgent(request.getHeader("User-Agent"));

            if (operationLog.recordParams()) {
                Map<String, Object> params = new HashMap<>();
                Enumeration<String> paramNames = request.getParameterNames();
                while (paramNames.hasMoreElements()) {
                    String paramName = paramNames.nextElement();
                    params.put(paramName, request.getParameter(paramName));
                }
                record.setRequestParams(params.toString());
            }
        }

        Object result = null;
        try {
            result = point.proceed();
            record.setSuccess(true);

            if (operationLog.recordResult() && result != null) {
                record.setResponseResult(result.toString());
            }

            return result;
        } catch (Throwable e) {
            record.setSuccess(false);
            if (operationLog.recordException()) {
                record.setException(e.getMessage());
            }
            throw e;
        } finally {
            record.setExecuteTime(System.currentTimeMillis() - startTime);
            logOperation(record);
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-ForwardedFor");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void logOperation(OperationLogRecord record) {
        log.info(
                "[操作日志] 模块={}, 类型={}, 描述={}, 方法={}, IP={}, 耗时={}ms, 成功={}",
                record.getModule(),
                record.getType(),
                record.getDescription(),
                record.getMethod(),
                record.getIp(),
                record.getExecuteTime(),
                record.getSuccess());

        // 发送到 Kafka 日志中心
        try {
            CloudEventMessage<OperationLogRecord> event =
                    CloudEventMessage.of("operation.log", "common-log-aspect", record);
            kafkaProducer.send(KafkaConstants.TOPIC_OPERATION_LOG, event);
        } catch (Exception e) {
            log.error("发送操作日志到 Kafka 失败", e);
        }
    }
}
