package com.ai.cloud.common.log.store;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import com.ai.cloud.common.log.model.OperationLogRecord;

/**
 * 操作日志存储（内存实现，生产环境应使用数据库）
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-15
 */
public class OperationLogStore {

    private static final Map<Long, OperationLogRecord> LOG_STORE = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GENERATOR = new AtomicLong(1);
    private static final int MAX_SIZE = 10000;
    private static final int CLEANUP_SIZE = 1000;

    /** 添加操作日志 */
    public static void addLog(OperationLogRecord record) {
        long id = ID_GENERATOR.getAndIncrement();
        LOG_STORE.put(id, record);

        // 限制存储数量，避免内存溢出
        if (LOG_STORE.size() > MAX_SIZE) {
            cleanupOldest();
        }
    }

    /** 查询操作日志列表 */
    public static List<OperationLogRecord> queryLogs(String username, String module, String type) {

        List<OperationLogRecord> logs = new ArrayList<>(LOG_STORE.values());

        if (username != null && !username.isEmpty()) {
            logs =
                    logs.stream()
                            .filter(l -> username.equals(l.getUsername()))
                            .collect(Collectors.toList());
        }
        if (module != null && !module.isEmpty()) {
            logs =
                    logs.stream()
                            .filter(l -> module.equals(l.getModule()))
                            .collect(Collectors.toList());
        }
        if (type != null && !type.isEmpty()) {
            logs = logs.stream().filter(l -> type.equals(l.getType())).collect(Collectors.toList());
        }

        // 按时间倒序
        logs.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return logs;
    }

    /** 获取总数 */
    public static int getTotal(String username, String module, String type) {
        return queryLogs(username, module, type).size();
    }

    /** 清理最早的日志 */
    private static void cleanupOldest() {
        List<Long> oldestIds =
                LOG_STORE.keySet().stream()
                        .sorted()
                        .limit(CLEANUP_SIZE)
                        .collect(Collectors.toList());
        oldestIds.forEach(LOG_STORE::remove);
    }
}
