package com.ai.cloud.common.kafka.template;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.kafka.support.SendResult;

/**
 * 批量发送结果
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public class BatchSendResult {

    private final List<CompletableFuture<SendResult<String, Object>>> futures = new ArrayList<>();
    private final List<SendResult<String, Object>> successes = new ArrayList<>();
    private final List<FailureInfo> failures = new ArrayList<>();

    /** 添加Future */
    public void addFuture(CompletableFuture<SendResult<String, Object>> future) {
        futures.add(future);
    }

    /** 添加成功结果 */
    public void addSuccess(SendResult<String, Object> result) {
        successes.add(result);
    }

    /** 添加失败信息 */
    public void addFailure(String key, Throwable throwable) {
        failures.add(new FailureInfo(key, throwable));
    }

    /** 等待所有发送完成 */
    public void waitForAll() {
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    /** 获取Future列表 */
    public List<CompletableFuture<SendResult<String, Object>>> getFutures() {
        return new ArrayList<>(futures);
    }

    /** 获取成功结果列表 */
    public List<SendResult<String, Object>> getSuccesses() {
        return new ArrayList<>(successes);
    }

    /** 获取失败信息列表 */
    public List<FailureInfo> getFailures() {
        return new ArrayList<>(failures);
    }

    /** 获取成功数量 */
    public int getSuccessCount() {
        return successes.size();
    }

    /** 获取失败数量 */
    public int getFailureCount() {
        return failures.size();
    }

    /** 是否全部成功 */
    public boolean isAllSuccessful() {
        return failures.isEmpty();
    }

    /** 失败信息内部类 */
    public static class FailureInfo {
        private final String key;
        private final Throwable throwable;

        public FailureInfo(String key, Throwable throwable) {
            this.key = key;
            this.throwable = throwable;
        }

        public String getKey() {
            return key;
        }

        public Throwable getThrowable() {
            return throwable;
        }
    }
}
