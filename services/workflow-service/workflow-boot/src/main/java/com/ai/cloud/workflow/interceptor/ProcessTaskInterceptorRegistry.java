package com.ai.cloud.workflow.interceptor;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 流程任务拦截器注册与执行器 自动注册所有 ProcessTaskInterceptor 实现类，按流程定义 Key 分组 支持拦截器链有序执行
 *
 * @author libin
 * @version V1.0
 * @since 2026-05-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessTaskInterceptorRegistry {

    private final List<ProcessTaskInterceptor> interceptors;
    private final Map<String, List<ProcessTaskInterceptor>> registry = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // 按 processDefinitionKey 分组并排序
        interceptors.stream()
                .collect(
                        Collectors.groupingBy(
                                ProcessTaskInterceptor::supportedProcessDefinitionKey))
                .forEach(
                        (key, list) -> {
                            list.sort(Comparator.comparingInt(ProcessTaskInterceptor::order));
                            registry.put(key, list);
                            log.info("注册流程拦截器: processDefKey={}, 拦截器数={}", key, list.size());
                        });

        log.info("流程拦截器注册完成，共 {} 个流程类型", registry.size());
    }

    /**
     * 执行任务创建拦截器链
     *
     * @param context 任务上下文
     */
    public void executeOnTaskCreate(TaskContext context) {
        List<ProcessTaskInterceptor> list = registry.get(context.getProcessDefinitionKey());
        if (list == null || list.isEmpty()) {
            log.debug("流程 [{}] 未注册拦截器，跳过执行", context.getProcessDefinitionKey());
            return;
        }

        log.debug(
                "执行任务创建拦截器链: processDefKey={}, 拦截器数={}",
                context.getProcessDefinitionKey(),
                list.size());

        for (ProcessTaskInterceptor interceptor : list) {
            try {
                log.debug("执行拦截器: {}", interceptor.getClass().getSimpleName());
                interceptor.onTaskCreate(context);
            } catch (Exception e) {
                log.error(
                        "拦截器执行失败: processDefKey={}, interceptor={}, error={}",
                        context.getProcessDefinitionKey(),
                        interceptor.getClass().getSimpleName(),
                        e.getMessage(),
                        e);
                throw e;
            }
        }
    }

    /**
     * 执行任务完成拦截器链
     *
     * @param context 任务上下文
     */
    public void executeOnTaskComplete(TaskContext context) {
        List<ProcessTaskInterceptor> list = registry.get(context.getProcessDefinitionKey());
        if (list == null || list.isEmpty()) {
            log.debug("流程 [{}] 未注册拦截器，跳过执行", context.getProcessDefinitionKey());
            return;
        }

        log.debug(
                "执行任务完成拦截器链: processDefKey={}, 拦截器数={}",
                context.getProcessDefinitionKey(),
                list.size());

        for (ProcessTaskInterceptor interceptor : list) {
            try {
                log.debug("执行拦截器: {}", interceptor.getClass().getSimpleName());
                interceptor.onTaskComplete(context);
            } catch (Exception e) {
                log.error(
                        "拦截器执行失败: processDefKey={}, interceptor={}, error={}",
                        context.getProcessDefinitionKey(),
                        interceptor.getClass().getSimpleName(),
                        e.getMessage(),
                        e);
                throw e;
            }
        }
    }

    /**
     * 获取指定流程的所有拦截器
     *
     * @param processDefinitionKey 流程定义 Key
     * @return 拦截器列表
     */
    public List<ProcessTaskInterceptor> getInterceptors(String processDefinitionKey) {
        return registry.getOrDefault(processDefinitionKey, List.of());
    }

    /**
     * 获取所有已注册的流程类型
     *
     * @return 流程定义 Key 列表
     */
    public List<String> getRegisteredProcessKeys() {
        return registry.keySet().stream().sorted().collect(Collectors.toList());
    }
}
