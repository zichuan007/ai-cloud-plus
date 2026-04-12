package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

/**
 * 流程引擎健康检查服务接口 基于 Flowable 原表查询引擎状态和统计信息
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public interface EngineHealthService {

    /**
     * 获取引擎基本信息
     *
     * @return 引擎信息
     */
    Map<String, Object> getEngineInfo();

    /**
     * 获取引擎运行状态
     *
     * @return 运行状态
     */
    String getEngineStatus();

    /**
     * 获取引擎统计数据
     *
     * @return 统计数据
     */
    Map<String, Object> getEngineStatistics();

    /**
     * 获取最近部署记录
     *
     * @param limit 限制数量
     * @return 部署记录列表
     */
    List<Map<String, Object>> getRecentDeployments(int limit);
}
