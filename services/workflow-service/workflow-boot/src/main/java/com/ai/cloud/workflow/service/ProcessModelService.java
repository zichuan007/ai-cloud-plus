package com.ai.cloud.workflow.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

/**
 * 流程模型服务接口 基于 Flowable 原表 ACT_RE_MODEL 实现流程模型的在线设计与管理
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
public interface ProcessModelService {

    /**
     * 创建流程模型
     *
     * @param name 模型名称
     * @param key 模型 Key
     * @param category 分类
     * @param description 描述
     * @return 模型 ID
     */
    String createModel(String name, String key, String category, String description);

    /**
     * 更新流程模型
     *
     * @param modelId 模型 ID
     * @param name 模型名称
     * @param description 描述
     */
    void updateModel(String modelId, String name, String description);

    /**
     * 保存模型 XML
     *
     * @param modelId 模型 ID
     * @param xml BPMN XML 内容
     */
    void saveModelXml(String modelId, String xml);

    /**
     * 获取模型列表
     *
     * @return 模型列表
     */
    List<Map<String, Object>> getModelList();

    /**
     * 获取模型详情
     *
     * @param modelId 模型 ID
     * @return 模型详情
     */
    Map<String, Object> getModelDetail(String modelId);

    /**
     * 获取模型 XML
     *
     * @param modelId 模型 ID
     * @return BPMN XML 内容
     */
    String getModelXml(String modelId);

    /**
     * 删除模型
     *
     * @param modelId 模型 ID
     */
    void deleteModel(String modelId);

    /**
     * 导入流程模型
     *
     * @param file BPMN XML 文件
     * @return 模型 ID
     */
    String importModel(MultipartFile file);

    /**
     * 部署模型 将模型转换为流程定义并部署
     *
     * @param modelId 模型 ID
     * @return 流程定义 ID
     */
    String deployModel(String modelId);
}
