# Flowable 架构升级技术方案

**文档版本**: V1.0  
**创建日期**: 2026-05-02  
**适用范围**: workflow-service 模块  

---

## 一、背景与目标

### 1.1 现状问题
| 问题域 | 具体表现 | 影响 |
|:---|:---|:---|
| **强耦合** | Service 层直接注入 RuntimeService/TaskService 等 Flowable 原生 API | 引擎替换成本高，单元测试困难 |
| **事件监听器臃肿** | WorkflowEventListener 承担 7+ 种事件处理，包含通知、视图更新、日志记录 | 违反单一职责，isFailOnException=false 存在数据一致性风险 |
| **流程定制困难** | 新增流程类型需修改核心 Service 代码 | 违反开闭原则，回归测试成本高 |

### 1.2 升级目标
1. **Gateway 防腐层**: 隔离 Flowable 原生 API，核心业务只依赖 Gateway 接口
2. **事件桥接模式**: Flowable 事件 -> Spring 事件，切断循环依赖，保证数据一致性
3. **流程拦截器链**: 支持流程级定制，新增流程零侵入

### 1.3 架构约束
- 保持当前微服务三层架构 (api/dao/service)，不迁移 COLA
- 向后兼容，现有 Controller/VO/DTO 接口不变
- 分阶段实施，每阶段可独立回滚

---

## 二、技术方案设计

### 2.1 Gateway 防腐层

#### 2.1.1 设计原则
```
┌─────────────────────────────────────────────────┐
│                 Service 层                       │
│  (WorkflowProcessService, WorkflowCoreService)   │
│         只依赖 ProcessEngineGateway 接口          │
└────────────────────┬────────────────────────────┘
                     │ 依赖倒置
┌────────────────────▼────────────────────────────┐
│           ProcessEngineGateway (接口)             │
│  定义 20+ 个核心操作，无 Flowable 类型暴露         │
└────────────────────┬────────────────────────────┘
                     │ 实现
┌────────────────────▼────────────────────────────┐
│       FlowableProcessEngineGateway (实现)         │
│  封装 RuntimeService/TaskService/HistoryService   │
└─────────────────────────────────────────────────┘
```

#### 2.1.2 接口定义
```java
// 位置: workflow-service/src/main/java/com/ai/cloud/workflow/gateway/ProcessEngineGateway.java
public interface ProcessEngineGateway {
    
    // === 流程实例操作 ===
    String startProcess(String processDefKey, String businessKey, Map<String, Object> variables);
    void deleteProcessInstance(String processInstanceId, String reason);
    void suspendProcessInstance(String processInstanceId);
    void activateProcessInstance(String processInstanceId);
    ProcessInstanceDetail getProcessInstance(String processInstanceId);
    
    // === 任务操作 ===
    TaskDetail getTask(String taskId);
    void completeTask(String taskId, Map<String, Object> variables);
    void claimTask(String taskId, String userId);
    void setAssignee(String taskId, String userId);
    void delegateTask(String taskId, String userId);
    void addCandidateUser(String taskId, String userId);
    List<TaskDetail> getActiveTasksByProcessInstanceId(String processInstanceId);
    boolean isTaskCandidateUser(String taskId, String userId);
    
    // === 流程变量 ===
    void setProcessVariables(String processInstanceId, Map<String, Object> variables);
    Object getProcessVariable(String processInstanceId, String variableName);
    void removeProcessVariable(String processInstanceId, String variableName);
    
    // === 流程跳转 ===
    ChangeActivityStateBuilder createChangeActivityStateBuilder(String processInstanceId);
    
    // === 历史查询 ===
    List<HistoricTaskDetail> getHistoricTasksByProcessInstanceId(String processInstanceId);
    
    // === BPMN 模型 ===
    BpmnModel getBpmnModel(String processDefinitionId);
    
    // === 评论 ===
    void addComment(String taskId, String processInstanceId, String comment);
}
```

#### 2.1.3 DTO 定义 (隔离 Flowable 类型)
```java
// 位置: workflow-service/src/main/java/com/ai/cloud/workflow/gateway/dto/
// ProcessInstanceDetail, TaskDetail, HistoricTaskDetail 等
// 这些 DTO 只包含业务需要的字段，不暴露 Flowable 内部结构
```

#### 2.1.4 实施影响范围
| 文件 | 变更类型 | 说明 |
|:---|:---|:---|
| `gateway/ProcessEngineGateway.java` | 新增 | 网关接口 |
| `gateway/impl/FlowableProcessEngineGateway.java` | 新增 | 网关实现 |
| `gateway/dto/*.java` | 新增 | 数据传输对象 |
| `service/impl/WorkflowProcessServiceImpl.java` | 修改 | 替换 Flowable 服务注入为 Gateway |
| `service/impl/WorkflowCoreServiceImpl.java` | 修改 | 替换 Flowable 服务注入为 Gateway |
| `util/WorkflowActionRecorder.java` | 修改 | 替换 Flowable 服务注入为 Gateway |
| `util/CosignatureHandler.java` | 修改 | 替换 Flowable 服务注入为 Gateway |
| `config/WorkflowConfiguration.java` | 修改 | 注册 Gateway Bean |

---

### 2.2 事件桥接模式

#### 2.2.1 设计原则
```
┌─────────────────────────────────────────────────┐
│              Flowable 引擎                        │
│         触发 FlowableEvent                       │
└────────────────────┬────────────────────────────┘
                     │ 监听
┌────────────────────▼────────────────────────────┐
│          FlowableEventBridge                     │
│  职责: FlowableEvent -> Spring ApplicationEvent  │
│  isFailOnException = true (失败阻断流程)          │
└────────────────────┬────────────────────────────┘
                     │ 发布
┌────────────────────▼────────────────────────────┐
│           Spring 事件总线                        │
│  TaskCreatedEvent / TaskCompletedEvent / ...     │
└────────────────────┬────────────────────────────┘
                     │ @EventListener
┌────────────────────▼────────────────────────────┐
│           业务监听器 (多个)                       │
│  - TaskViewListener (更新视图)                   │
│  - ApprovalRecordListener (记录日志)             │
│  - NotificationListener (发送通知)               │
└─────────────────────────────────────────────────┘
```

#### 2.2.2 核心组件
```java
// 1. 事件定义 (workflow-service/src/main/java/com/ai/cloud/workflow/event/)
public class TaskCreatedEvent extends ApplicationEvent {
    private final String taskId;
    private final String taskDefinitionKey;
    private final String processInstanceId;
    private final String assignee;
    // ... 构造函数和 getter
}

public class TaskCompletedEvent extends ApplicationEvent { ... }
public class ProcessCompletedEvent extends ApplicationEvent { ... }

// 2. 桥接器 (workflow-service/src/main/java/com/ai/cloud/workflow/listener/FlowableEventBridge.java)
@Component
@RequiredArgsConstructor
public class FlowableEventBridge implements FlowableEventListener {
    private final ApplicationEventPublisher eventPublisher;
    
    @Override
    public void onEvent(FlowableEvent event) {
        // 只负责事件转换，不处理业务逻辑
        if (event instanceof FlowableEngineEntityEvent) {
            FlowableEngineEntityEvent entityEvent = (FlowableEngineEntityEvent) event;
            switch ((FlowableEngineEventType) entityEvent.getType()) {
                case TASK_CREATED:
                    eventPublisher.publishEvent(new TaskCreatedEvent(this, entityEvent));
                    break;
                case TASK_COMPLETED:
                    eventPublisher.publishEvent(new TaskCompletedEvent(this, entityEvent));
                    break;
                case PROCESS_COMPLETED:
                    eventPublisher.publishEvent(new ProcessCompletedEvent(this, entityEvent));
                    break;
            }
        }
    }
    
    @Override
    public boolean isFailOnException() { return true; } // 关键: 失败阻断流程
}

// 3. 业务监听器 (拆分职责)
@Component
public class TaskViewUpdateListener {
    @EventListener
    public void onTaskCreated(TaskCreatedEvent event) { ... }
    @EventListener
    public void onTaskCompleted(TaskCompletedEvent event) { ... }
}

@Component
public class ApprovalRecordListener {
    @EventListener
    public void onTaskCompleted(TaskCompletedEvent event) { ... }
}

@Component
public class NotificationListener {
    @EventListener
    public void onTaskAssigned(TaskAssignedEvent event) { ... }
    @EventListener
    public void onProcessCompleted(ProcessCompletedEvent event) { ... }
}
```

#### 2.2.3 实施影响范围
| 文件 | 变更类型 | 说明 |
|:---|:---|:---|
| `event/TaskCreatedEvent.java` | 新增 | Spring 事件定义 |
| `event/TaskCompletedEvent.java` | 新增 | Spring 事件定义 |
| `event/ProcessCompletedEvent.java` | 新增 | Spring 事件定义 |
| `listener/FlowableEventBridge.java` | 新增 | 事件桥接器 |
| `listener/TaskViewUpdateListener.java` | 新增 | 视图更新监听器 |
| `listener/ApprovalRecordListener.java` | 新增 | 审批记录监听器 |
| `listener/NotificationListener.java` | 新增 | 通知监听器 |
| `service/WorkflowEventListener.java` | 废弃 | 原监听器标记 @Deprecated |
| `config/WorkflowConfiguration.java` | 修改 | 注册桥接器 |
| `config/FlowableConfig.java` | 修改 | 注册桥接器到 Flowable |

---

### 2.3 流程拦截器机制

#### 2.3.1 设计原则
```
┌─────────────────────────────────────────────────┐
│              Flowable 引擎                        │
│         触发任务创建/完成事件                     │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│          FlowableEventBridge                     │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│        ProcessTaskInterceptorRegistry            │
│  1. 根据 processDefinitionKey 匹配拦截器          │
│  2. 按 order 排序执行拦截器链                     │
│  3. 支持中断流程 (抛出异常)                       │
└────────┬──────────────────────┬──────────────────┘
         │                      │
┌────────▼────────┐    ┌────────▼────────────────┐
│ LeaveHandler    │    │ PurchaseOrderHandler    │
│ order=100       │    │ order=200               │
│ 请假定制逻辑     │    │ 采购单定制逻辑           │
└─────────────────┘    └─────────────────────────┘
```

#### 2.3.2 核心接口
```java
// 位置: workflow-service/src/main/java/com/ai/cloud/workflow/interceptor/
public interface ProcessTaskInterceptor {
    
    /** 支持的流程定义 Key */
    String supportedProcessDefinitionKey();
    
    /** 任务创建时执行 */
    default void onTaskCreate(TaskContext context) {}
    
    /** 任务完成时执行 */
    default void onTaskComplete(TaskContext context) {}
    
    /** 执行顺序 (越小越先执行) */
    default int order() { return 0; }
}

// 上下文对象
@Data
@Builder
public class TaskContext {
    private String taskId;
    private String taskDefinitionKey;
    private String processInstanceId;
    private String processDefinitionKey;
    private String assignee;
    private Map<String, Object> variables;
}
```

#### 2.3.3 注册与执行
```java
@Component
@RequiredArgsConstructor
public class ProcessTaskInterceptorRegistry {
    private final List<ProcessTaskInterceptor> interceptors;
    private final Map<String, List<ProcessTaskInterceptor>> registry = new ConcurrentHashMap<>();
    
    @PostConstruct
    public void init() {
        // 按 processDefinitionKey 分组并排序
        interceptors.stream()
            .collect(Collectors.groupingBy(ProcessTaskInterceptor::supportedProcessDefinitionKey))
            .forEach((key, list) -> {
                list.sort(Comparator.comparingInt(ProcessTaskInterceptor::order));
                registry.put(key, list);
            });
    }
    
    public void executeOnTaskCreate(TaskContext context) {
        List<ProcessTaskInterceptor> list = registry.get(context.getProcessDefinitionKey());
        if (list != null) {
            list.forEach(i -> i.onTaskCreate(context));
        }
    }
    
    public void executeOnTaskComplete(TaskContext context) {
        List<ProcessTaskInterceptor> list = registry.get(context.getProcessDefinitionKey());
        if (list != null) {
            list.forEach(i -> i.onTaskComplete(context));
        }
    }
}
```

#### 2.3.4 集成到事件桥接
```java
// NotificationListener 中调用拦截器
@Component
@RequiredArgsConstructor
public class NotificationListener {
    private final ProcessTaskInterceptorRegistry interceptorRegistry;
    
    @EventListener
    public void onTaskCreated(TaskCreatedEvent event) {
        TaskContext context = TaskContext.builder()
            .taskId(event.getTaskId())
            .processDefinitionKey(event.getProcessDefinitionKey())
            .variables(event.getVariables())
            .build();
        interceptorRegistry.executeOnTaskCreate(context);
    }
}
```

#### 2.3.5 实施影响范围
| 文件 | 变更类型 | 说明 |
|:---|:---|:---|
| `interceptor/ProcessTaskInterceptor.java` | 新增 | 拦截器接口 |
| `interceptor/TaskContext.java` | 新增 | 上下文对象 |
| `interceptor/ProcessTaskInterceptorRegistry.java` | 新增 | 注册与执行器 |
| `interceptor/impl/LeaveRequestInterceptor.java` | 新增 | 示例: 请假流程 |
| `listener/NotificationListener.java` | 修改 | 集成拦截器调用 |

---

## 三、实施计划

### Phase 1: Gateway 防腐层 (预计 2-3 小时)
1. 创建 `gateway/` 包及接口定义
2. 创建 `gateway/dto/` 数据传输对象
3. 实现 `FlowableProcessEngineGateway`
4. 修改 `WorkflowProcessServiceImpl` 使用 Gateway
5. 修改 `WorkflowCoreServiceImpl` 使用 Gateway
6. 修改 `WorkflowActionRecorder` 使用 Gateway
7. 修改 `CosignatureHandler` 使用 Gateway
8. 编译验证

### Phase 2: 事件桥接模式 (预计 2-3 小时)
1. 创建 `event/` 包及 Spring 事件定义
2. 实现 `FlowableEventBridge`
3. 拆分 `WorkflowEventListener` 为三个监听器
4. 修改 `FlowableConfig` 注册桥接器
5. 标记原 `WorkflowEventListener` 为 @Deprecated
6. 编译验证

### Phase 3: 流程拦截器机制 (预计 1-2 小时)
1. 创建 `interceptor/` 包及接口定义
2. 实现 `ProcessTaskInterceptorRegistry`
3. 创建示例拦截器 `LeaveRequestInterceptor`
4. 集成到事件监听器
5. 编译验证

### Phase 4: 验证与清理 (预计 1 小时)
1. 全量编译检查
2. 删除废弃代码 (可选)
3. 输出变更总结

---

## 四、风险控制

| 风险项 | 应对措施 |
|:---|:---|
| Gateway 接口设计不完整 | 先梳理所有 Flowable 调用点，确保接口覆盖 |
| 事件桥接导致性能下降 | Spring 事件默认同步，性能损耗可忽略；如需异步可加 @Async |
| 拦截器执行顺序混乱 | 明确 order 约定，日志记录执行顺序 |
| 向后兼容问题 | 保持现有 Controller/VO 接口不变，只改内部实现 |

---

## 五、验收标准

1. **编译通过**: `mvn clean compile -pl services/workflow-service -am` 无错误
2. **Gateway 覆盖**: 所有 Service 层不再直接注入 Flowable 原生服务
3. **事件桥接**: FlowableEventBridge 存在且 isFailOnException=true
4. **拦截器可用**: 新增流程拦截器无需修改核心代码
5. **代码规范**: 无全限定包名，无 Emoji 注释
