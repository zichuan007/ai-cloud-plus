package com.ai.cloud.workflow.interceptor;

/**
 * 流程任务拦截器接口 支持按流程定义 Key 定制任务创建/完成时的业务逻辑 新增流程只需实现此接口并注册为 Spring Bean，无需修改核心代码
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
public interface ProcessTaskInterceptor {

    /**
     * 支持的流程定义 Key 拦截器仅对匹配的流程生效
     *
     * @return 流程定义 Key
     */
    String supportedProcessDefinitionKey();

    /**
     * 任务创建时执行 可用于：发送通知、校验数据、设置特殊变量等
     *
     * @param context 任务上下文
     */
    default void onTaskCreate(TaskContext context) {
        // 默认不执行任何操作
    }

    /**
     * 任务完成时执行 可用于：更新外部系统、计算指标、触发后续流程等
     *
     * @param context 任务上下文
     */
    default void onTaskComplete(TaskContext context) {
        // 默认不执行任何操作
    }

    /**
     * 执行顺序 (越小越先执行) 同一流程可注册多个拦截器，按 order 排序执行
     *
     * @return 顺序值，默认 0
     */
    default int order() {
        return 0;
    }
}
