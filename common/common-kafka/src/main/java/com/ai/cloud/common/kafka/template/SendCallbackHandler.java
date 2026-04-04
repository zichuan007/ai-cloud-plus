package com.ai.cloud.common.kafka.template;

import java.util.concurrent.CompletableFuture;

import org.springframework.kafka.support.SendResult;

import com.ai.cloud.common.kafka.exception.KafkaSendException;

/**
 * 发送回调处理器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class SendCallbackHandler {

    /** 处理发送成功回调 */
    public static CompletableFuture<SendResult<String, Object>> onSuccess(
            String topic, String key, Object payload) {
        return CompletableFuture.completedFuture(null);
    }

    /** 处理发送失败回调 */
    public static CompletableFuture<SendResult<String, Object>> onError(
            String topic, String key, Object payload, Exception exception) {
        CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
        future.completeExceptionally(new KafkaSendException(topic, key, payload, exception));
        return future;
    }

    /** 创建发送结果回调 */
    public static java.util.function.BiConsumer<SendResult<String, Object>, Throwable>
            createCallback(String topic, String key, Object payload) {
        return (result, ex) -> {
            if (ex != null) {
                onError(topic, key, payload, (Exception) ex);
            } else {
                onSuccess(topic, key, payload);
            }
        };
    }
}
