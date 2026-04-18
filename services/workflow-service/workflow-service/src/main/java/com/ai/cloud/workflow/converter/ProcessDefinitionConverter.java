package com.ai.cloud.workflow.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.api.vo.ProcessDefinitionVO;

/**
 * 流程定义转换器 负责 ProcessDefinition 与 ProcessDefinitionVO 之间的转换。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class ProcessDefinitionConverter {

    /**
     * 将 Flowable ProcessDefinition 转换为 ProcessDefinitionVO
     *
     * @param definition Flowable 流程定义对象
     * @return ProcessDefinitionVO 流程定义值对象
     */
    public ProcessDefinitionVO toVO(ProcessDefinition definition) {
        if (definition == null) {
            return null;
        }

        return ProcessDefinitionVO.builder()
                .id(definition.getId())
                .name(definition.getName())
                .key(definition.getKey())
                .version(definition.getVersion())
                .category(definition.getCategory())
                .description(definition.getDescription())
                .build();
    }

    /**
     * 将 Flowable ProcessDefinition 列表转换为 ProcessDefinitionVO 列表
     *
     * @param definitions Flowable 流程定义对象列表
     * @return ProcessDefinitionVO 流程定义值对象列表
     */
    public List<ProcessDefinitionVO> toVOList(List<ProcessDefinition> definitions) {
        if (definitions == null || definitions.isEmpty()) {
            return Collections.emptyList();
        }

        return definitions.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }
}
