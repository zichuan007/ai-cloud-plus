package com.ai.cloud.workflow.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.ai.cloud.workflow.service.ProcessModelService;
import com.ai.cloud.workflow.util.BpmnXmlParser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程模型服务实现类 基于 Flowable 原表 ACT_RE_MODEL 实现
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessModelServiceImpl implements ProcessModelService {

    private final RepositoryService repositoryService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createModel(String name, String key, String category, String description) {

        try {
            Model model = repositoryService.newModel();
            model.setName(name);
            model.setKey(key);
            model.setCategory(category);
            model.setMetaInfo(createMetaInfo(name, description));
            model.setVersion(1);

            repositoryService.saveModel(model);

            // 创建空的 BPMN 模型
            String defaultXml = createDefaultBpmnXml(key, name);
            repositoryService.addModelEditorSource(
                    model.getId(), defaultXml.getBytes(StandardCharsets.UTF_8));

            log.info("创建流程模型成功: id={}, name={}, key={}", model.getId(), name, key);
            return model.getId();
        } catch (Exception e) {
            log.error("创建流程模型失败", e);
            throw new RuntimeException("创建流程模型失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateModel(String modelId, String name, String description) {

        try {
            Model model = repositoryService.getModel(modelId);
            if (model == null) {
                throw new RuntimeException("模型不存在: " + modelId);
            }

            if (StringUtils.hasText(name)) {
                model.setName(name);
            }
            if (description != null) {
                model.setMetaInfo(
                        createMetaInfo(name != null ? name : model.getName(), description));
            }

            repositoryService.saveModel(model);
            log.info("更新流程模型成功: id={}", modelId);
        } catch (Exception e) {
            log.error("更新流程模型失败: id={}", modelId, e);
            throw new RuntimeException("更新流程模型失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveModelXml(String modelId, String xml) {

        try {
            Model model = repositoryService.getModel(modelId);
            if (model == null) {
                throw new RuntimeException("模型不存在: " + modelId);
            }

            repositoryService.addModelEditorSource(modelId, xml.getBytes(StandardCharsets.UTF_8));

            log.info("保存模型 XML 成功: id={}", modelId);
        } catch (Exception e) {
            log.error("保存模型 XML 失败: id={}", modelId, e);
            throw new RuntimeException("保存模型 XML 失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> getModelList() {

        try {
            List<Model> models = repositoryService.createModelQuery().list();
            List<Map<String, Object>> result = new ArrayList<>();

            for (Model model : models) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", model.getId());
                map.put("name", model.getName());
                map.put("key", model.getKey());
                map.put("category", model.getCategory());
                map.put("version", model.getVersion());
                map.put("createTime", model.getCreateTime());
                map.put("lastUpdateTime", model.getLastUpdateTime());

                // 检查是否已部署
                boolean deployed = checkIfDeployed(model.getKey());
                map.put("status", deployed ? 1 : 0);
                map.put("statusText", deployed ? "已部署" : "草稿");

                result.add(map);
            }

            return result;
        } catch (Exception e) {
            log.error("获取模型列表失败", e);
            throw new RuntimeException("获取模型列表失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getModelDetail(String modelId) {

        try {
            Model model = repositoryService.getModel(modelId);
            if (model == null) {
                throw new RuntimeException("模型不存在: " + modelId);
            }

            Map<String, Object> map = new HashMap<>();
            map.put("id", model.getId());
            map.put("name", model.getName());
            map.put("key", model.getKey());
            map.put("category", model.getCategory());
            map.put("version", model.getVersion());
            map.put("createTime", model.getCreateTime());
            map.put("lastUpdateTime", model.getLastUpdateTime());

            // 检查是否已部署
            boolean deployed = checkIfDeployed(model.getKey());
            map.put("status", deployed ? 1 : 0);
            map.put("statusText", deployed ? "已部署" : "草稿");

            // 获取 metaInfo 中的描述
            try {
                if (StringUtils.hasText(model.getMetaInfo())) {
                    ObjectNode metaInfo = (ObjectNode) objectMapper.readTree(model.getMetaInfo());
                    map.put(
                            "description",
                            metaInfo.has("description")
                                    ? metaInfo.get("description").asText()
                                    : "");
                }
            } catch (Exception e) {
                log.warn("解析 metaInfo 失败", e);
                map.put("description", "");
            }

            return map;
        } catch (Exception e) {
            log.error("获取模型详情失败: id={}", modelId, e);
            throw new RuntimeException("获取模型详情失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String getModelXml(String modelId) {

        try {
            byte[] bytes = repositoryService.getModelEditorSource(modelId);
            if (bytes == null || bytes.length == 0) {
                return "";
            }
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("获取模型 XML 失败: id={}", modelId, e);
            throw new RuntimeException("获取模型 XML 失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteModel(String modelId) {

        try {
            repositoryService.deleteModel(modelId);
            log.info("删除流程模型成功: id={}", modelId);
        } catch (Exception e) {
            log.error("删除流程模型失败: id={}", modelId, e);
            throw new RuntimeException("删除流程模型失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importModel(MultipartFile file) {

        try {
            // 1. 读取 XML 内容
            String xmlContent = new String(file.getBytes(), StandardCharsets.UTF_8);

            // 2. 生产环境标准：使用公共解析器提取元数据
            BpmnXmlParser.BpmnParseResult parseResult = BpmnXmlParser.parse(xmlContent);

            // 3. 创建 Model 对象
            Model model = repositoryService.newModel();
            model.setKey(parseResult.getKey());
            model.setName(parseResult.getName());
            model.setCategory(parseResult.getCategory()); // 使用解析到的分类
            model.setVersion(1);
            model.setMetaInfo(
                    createMetaInfo(parseResult.getName(), "从文件导入：" + file.getOriginalFilename()));

            // 4. 保存 Model
            repositoryService.saveModel(model);

            // 5. 将 XML 源码存入 ACT_GE_BYTEARRAY 并关联到 Model
            repositoryService.addModelEditorSource(model.getId(), file.getBytes());

            log.info(
                    "导入流程模型成功：id={}, name={}, key={}",
                    model.getId(),
                    parseResult.getName(),
                    parseResult.getKey());
            return model.getId();
        } catch (Exception e) {
            log.error("导入流程模型失败", e);
            throw new RuntimeException("导入流程模型失败：" + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deployModel(String modelId) {

        try {
            Model model = repositoryService.getModel(modelId);
            if (model == null) {
                throw new RuntimeException("模型不存在: " + modelId);
            }

            // 获取模型 XML
            byte[] bytes = repositoryService.getModelEditorSource(modelId);
            if (bytes == null || bytes.length == 0) {
                throw new RuntimeException("模型 BPMN 内容为空");
            }

            String bpmnXml = new String(bytes, StandardCharsets.UTF_8);

            // 部署流程
            Deployment deployment =
                    repositoryService
                            .createDeployment()
                            .name(model.getName())
                            .category(model.getCategory())
                            .addString(model.getKey() + ".bpmn20.xml", bpmnXml)
                            .deploy();

            // 获取部署后的流程定义
            ProcessDefinition processDefinition =
                    repositoryService
                            .createProcessDefinitionQuery()
                            .deploymentId(deployment.getId())
                            .singleResult();

            log.info(
                    "部署流程模型成功: modelId={}, deploymentId={}, processDefinitionId={}",
                    modelId,
                    deployment.getId(),
                    processDefinition.getId());

            return processDefinition.getId();
        } catch (Exception e) {
            log.error("部署流程模型失败: id={}", modelId, e);
            throw new RuntimeException("部署流程模型失败: " + e.getMessage(), e);
        }
    }

    /** 创建 metaInfo JSON */
    private String createMetaInfo(String name, String description) {

        try {
            ObjectNode metaInfo = objectMapper.createObjectNode();
            metaInfo.put("name", name);
            metaInfo.put("description", description != null ? description : "");
            return objectMapper.writeValueAsString(metaInfo);
        } catch (Exception e) {
            log.error("创建 metaInfo 失败", e);
            return "{}";
        }
    }

    /** 创建默认 BPMN XML */
    private String createDefaultBpmnXml(String key, String name) {

        return String.format(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                        + "<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\"\n"
                        + "  xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n"
                        + "  xmlns:flowable=\"http://flowable.org/bpmn\"\n"
                        + "  targetNamespace=\"http://www.flowable.org/processdef\">\n"
                        + "  <process id=\"%s\" name=\"%s\" isExecutable=\"true\">\n"
                        + "    <startEvent id=\"startEvent\" name=\"开始\" />\n"
                        + "  </process>\n"
                        + "</definitions>",
                key, name);
    }

    /** 检查流程是否已部署 */
    private boolean checkIfDeployed(String key) {

        try {
            long count =
                    repositoryService
                            .createProcessDefinitionQuery()
                            .processDefinitionKey(key)
                            .count();
            return count > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
