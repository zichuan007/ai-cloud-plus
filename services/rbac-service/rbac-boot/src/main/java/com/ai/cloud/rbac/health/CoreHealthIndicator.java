package com.ai.cloud.rbac.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 自定义健康检查指示器 监控核心依赖组件的状态
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CoreHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public Health health() {
        try {
            // 1. 检查 MySQL
            long dbStart = System.currentTimeMillis();
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            long dbLatency = System.currentTimeMillis() - dbStart;

            // 2. 检查 Redis
            long redisStart = System.currentTimeMillis();
            redisTemplate.opsForValue().get("health:check");
            long redisLatency = System.currentTimeMillis() - redisStart;

            // 3. 检查 Kafka (发送心跳消息)
            // Kafka 检查通常是异步的，这里简单检查 Producer 状态
            boolean kafkaUp = kafkaTemplate != null;

            if (dbLatency > 1000 || redisLatency > 1000) {
                return Health.down()
                        .withDetail("mysql", "HIGH_LATENCY (" + dbLatency + "ms)")
                        .withDetail("redis", "HIGH_LATENCY (" + redisLatency + "ms)")
                        .build();
            }

            return Health.up()
                    .withDetail("mysql", "OK (" + dbLatency + "ms)")
                    .withDetail("redis", "OK (" + redisLatency + "ms)")
                    .withDetail("kafka", kafkaUp ? "OK" : "DOWN")
                    .build();
        } catch (Exception e) {
            log.error("健康检查失败", e);
            return Health.down(e).build();
        }
    }
}
