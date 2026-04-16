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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.common.log.model.OperationLogRecord;
import com.ai.cloud.common.log.store.OperationLogStore;

/**
 * 操作日志切面
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Aspect
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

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
        String xForwardedFor = request.getHeader("X-Forwarded-For");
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

        // 存储到内存中供查询
        OperationLogStore.addLog(record);
    }
}
