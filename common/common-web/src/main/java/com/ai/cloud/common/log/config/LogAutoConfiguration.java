package com.ai.cloud.common.log.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.data.kafka.producer.CloudEventKafkaProducer;
import com.ai.cloud.common.log.aspect.OperationLogAspect;

/**
 * 日志自动配置 (Kafka 上报版 - 可插拔)
 *
 * @author libin
 * @version V2.1
 * @since 2026-04-10
 */
@Configuration
public class LogAutoConfiguration {

    /**
     * 只有当 Classpath 中存在 CloudEventKafkaProducer 时，才注册日志上报切面。
     * 这样 Gateway 等排除了 Kafka 的服务就不会报错。
     */
    @Bean
    @ConditionalOnClass(CloudEventKafkaProducer.class)
    @ConditionalOnMissingBean
    public OperationLogAspect operationLogAspect(CloudEventKafkaProducer kafkaProducer) {
        return new OperationLogAspect(kafkaProducer);
    }
}
