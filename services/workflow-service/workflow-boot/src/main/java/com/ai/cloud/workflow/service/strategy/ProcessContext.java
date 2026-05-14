package com.ai.cloud.workflow.service.strategy;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程上下文 封装流程执行时的关键信息，供审批人策略解析器使用
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessContext {

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 Key */
    private String processDefKey;

    /** 节点 ID */
    private String nodeId;

    /** 发起人 ID */
    private Long starterId;

    /** 发起人姓名 */
    private String starterName;

    /** 发起人部门 ID */
    private Long starterDeptId;

    /** 流程变量 */
    private Map<String, Object> variables;

    /** 租户 ID */
    private Long tenantId;

    /** 获取流程变量 */
    public Object getVariable(String key) {
        return variables != null ? variables.get(key) : null;
    }
}
