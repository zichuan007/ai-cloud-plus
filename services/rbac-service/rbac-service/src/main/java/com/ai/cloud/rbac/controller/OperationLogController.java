package com.ai.cloud.rbac.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.model.OperationLogRecord;
import com.ai.cloud.common.log.store.OperationLogStore;

import lombok.extern.slf4j.Slf4j;

/**
 * 操作日志查询控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-15
 */
@Slf4j
@RestController
@RequestMapping("/system/operation-logs")
public class OperationLogController {

    /** 查询操作日志列表 */
    @GetMapping
    public EnhancedResult<Map<String, Object>> getLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        // 获取总数
        int total = OperationLogStore.getTotal(username, module, type);

        // 查询并分页
        List<OperationLogRecord> logs = OperationLogStore.queryLogs(username, module, type);
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<OperationLogRecord> pageLogs =
                fromIndex < total ? logs.subList(fromIndex, toIndex) : new java.util.ArrayList<>();

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageLogs);
        result.put("total", total);
        result.put("current", page);
        result.put("size", pageSize);

        return EnhancedResult.success(result);
    }
}
