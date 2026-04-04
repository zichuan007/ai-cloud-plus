# ai-cloud-plus Kafka Starter 配置示例

# 将以下配置添加到 application.yml 中

ai:
cloud:
kafka:
enabled: true # 启用 Kafka 自动配置
bootstrap-servers: localhost:9092 # Kafka 服务器地址

      # 生产者配置
      producer:
        acks: all  # 确认机制
        retries: 3  # 重试次数
        batch-size: 16384  # 批次大小
        linger-ms: 1  # 延迟发送
        buffer-memory: 33554432  # 缓冲区大小
        compression-type: snappy  # 压缩类型

      # 消费者配置
      consumer:
        group-id: ${spring.application.name}-group  # 消费者组
        auto-offset-reset: latest  # 自动偏移量重置策略
        enable-auto-commit: false  # 禁用自动提交
        max-poll-records: 500  # 最大拉取记录数
        trusted-packages: com.ai.cloud.*  # 信任的包路径
        default-value-type: com.ai.cloud.common.kafka.event.DomainEvent  # 默认值类型

      # 监听器配置
      listener:
        concurrency: 3  # 并发消费者数量
        poll-timeout: 1000  # 轮询超时时间

      # 重试配置
      retry:
        enabled: true  # 启用重试
        max-attempts: 3  # 最大重试次数
        initial-interval: 1000  # 初始间隔 (ms)
        max-interval: 10000  # 最大间隔 (ms)
        multiplier: 2.0  # 间隔倍数

      # 死信队列配置
      dlq:
        enabled: true  # 启用死信队列
        suffix: .DLQ  # 死信队列 Topic 后缀
        max-retry-before-dlq: 3  # 进入死信队列前的最大重试次数

      # Topic 配置
      topic:
        auto-create: true  # 自动创建 Topic
        default-partitions: 3  # 默认分区数
        default-replication-factor: 1  # 默认副本因子

      # 审计日志配置
      audit:
        enabled: true  # 启用审计日志
        log-topic: kafka-audit  # 审计日志 Topic

      # 指标采集配置
      metrics:
        enabled: true  # 启用指标采集
        export-interval: 60  # 导出间隔 (秒)
