package com.ai.cloud.rbac.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.ai.cloud.common.core.response.EnhancedResult;

/**
 * 流程引擎服务 Feign 客户端。 用于跨服务调用 workflow-service 的接口。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-20
 */
@FeignClient(name = "workflow-service", path = "/workflow/notification")
public interface WorkflowServiceClient {

    /**
     * 获取通知渠道配置 (内部接口)。
     *
     * @return 渠道配置 Map
     */
    @GetMapping("/channel-configs")
    EnhancedResult<Map<String, Object>> getChannelConfigs();
}
