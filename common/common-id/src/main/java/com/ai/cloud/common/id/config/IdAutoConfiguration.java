package com.ai.cloud.common.id.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.id.snowflake.IdGenerator;
import com.ai.cloud.common.id.snowflake.SnowflakeIdGenerator;

/**
 * ID 生成器自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
public class IdAutoConfiguration {

    @Value("${id.generator.worker-id:0}")
    private long workerId;

    @Value("${id.generator.datacenter-id:0}")
    private long datacenterId;

    @Bean
    @ConditionalOnMissingBean
    public SnowflakeIdGenerator snowflakeIdGenerator() {
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(workerId, datacenterId);
        IdGenerator.init(workerId, datacenterId);
        return generator;
    }
}
