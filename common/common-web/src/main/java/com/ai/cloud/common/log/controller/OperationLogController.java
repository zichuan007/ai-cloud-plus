package com.ai.cloud.common.log.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.entity.SysOperationLog;
import com.ai.cloud.common.log.service.SysOperationLogService;

import lombok.RequiredArgsConstructor;

/**
 * 操作日志查询控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@RestController
@RequestMapping("/system/operation-logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final SysOperationLogService logService;

    /**
     * 分页查询操作日志列表
     *
     * @param username 操作人账号
     * @param module 操作模块
     * @param type 操作类型
     * @param current 当前页码
     * @param size 每页条数
     * @return 分页日志数据
     */
    @GetMapping
    public EnhancedResult<Map<String, Object>> getLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<SysOperationLog> page = new Page<>(current, size);
        QueryWrapper<SysOperationLog> wrapper = new QueryWrapper<>();

        if (username != null && !username.isEmpty()) {
            wrapper.like("username", username);
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq("module", module);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }

        wrapper.orderByDesc("create_time");

        IPage<SysOperationLog> result = logService.page(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());

        return EnhancedResult.success(data);
    }
}
