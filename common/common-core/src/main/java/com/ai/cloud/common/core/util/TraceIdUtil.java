package com.ai.cloud.common.core.util;

import org.slf4j.MDC;

/**
 * 调用链追踪工具类. 用于获取和设置调用链追踪ID（traceId） 支持通过MDC存储traceId，方便日志追踪
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-03
 */
public final class TraceIdUtil {

    private static final String TRACE_ID_KEY = "traceId";

    /** 私有构造函数，防止实例化. */
    private TraceIdUtil() {
        // 工具类构造函数
    }

    /**
     * 获取当前调用链追踪ID. 如果MDC中没有traceId，则生成一个新的
     *
     * @return traceId
     */
    public static String getTraceId() {

        String traceId = MDC.get(TRACE_ID_KEY);
        if (traceId == null || traceId.isEmpty()) {
            traceId = generateTraceId();
            MDC.put(TRACE_ID_KEY, traceId);
        }
        return traceId;
    }

    /**
     * 设置调用链追踪ID.
     *
     * @param traceId traceId
     */
    public static void setTraceId(final String traceId) {

        if (traceId != null && !traceId.isEmpty()) {
            MDC.put(TRACE_ID_KEY, traceId);
        }
    }

    /** 清除调用链追踪ID. */
    public static void clearTraceId() {

        MDC.remove(TRACE_ID_KEY);
    }

    /**
     * 生成新的traceId. 格式：时间戳-随机数
     *
     * @return 生成的traceId
     */
    private static String generateTraceId() {

        return System.currentTimeMillis() + "-" + ((int) (Math.random() * 10000));
    }
}
