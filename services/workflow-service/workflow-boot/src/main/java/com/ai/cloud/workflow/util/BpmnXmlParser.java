package com.ai.cloud.workflow.util;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.Process;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/** BPMN XML 解析工具类（生产级） 统一处理 XML 解析、校验与元数据提取 */
@Slf4j
public final class BpmnXmlParser {

    private BpmnXmlParser() {
        throw new UnsupportedOperationException("工具类禁止实例化");
    }

    /**
     * 解析 BPMN XML 内容，提取核心元数据
     *
     * @param xmlContent BPMN XML 字符串
     * @return 解析结果
     */
    public static BpmnParseResult parse(String xmlContent) {
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            throw new IllegalArgumentException("BPMN XML 内容不能为空");
        }

        try {
            BpmnXMLConverter converter = new BpmnXMLConverter();
            BpmnModel bpmnModel =
                    converter.convertToBpmnModel(
                            () ->
                                    new ByteArrayInputStream(
                                            xmlContent.getBytes(StandardCharsets.UTF_8)),
                            true, // 启用 XML Schema 校验
                            true // 启用安全解析模式
                            );

            Process process = bpmnModel.getMainProcess();
            if (process == null) {
                throw new IllegalArgumentException("BPMN 文件中未找到有效的 <process> 节点");
            }

            String key = process.getId();
            String name =
                    process.getName() != null && !process.getName().trim().isEmpty()
                            ? process.getName()
                            : key;
            String category = bpmnModel.getTargetNamespace();

            return new BpmnParseResult(key, name, category);
        } catch (Exception e) {
            log.error("BPMN XML 解析失败，请检查文件格式是否符合 BPMN 2.0 规范", e);
            throw new IllegalArgumentException("BPMN 文件格式无效：" + e.getMessage(), e);
        }
    }

    /** 解析结果载体 */
    @Data
    public static class BpmnParseResult {
        private final String key;
        private final String name;
        private final String category;

        public BpmnParseResult(String key, String name, String category) {
            this.key = key;
            this.name = name;
            this.category = category;
        }
    }
}
