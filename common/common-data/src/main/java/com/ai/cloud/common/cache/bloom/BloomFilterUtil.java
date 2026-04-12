package com.ai.cloud.common.cache.bloom;

import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 布隆过滤器工具类 用于防止缓存穿透，在查询 DB 前快速判断 key 是否可能存在
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BloomFilterUtil {

    private final RedissonClient redissonClient;

    /**
     * 获取或创建布隆过滤器
     *
     * @param name 布隆过滤器名称
     * @param expectedInsertions 预期插入的元素数量
     * @param falsePositiveProbability 允许的误判率 (0.01 = 1%)
     * @return RBloomFilter 实例
     */
    public <T> RBloomFilter<T> getOrCreateFilter(
            String name, long expectedInsertions, double falsePositiveProbability) {

        RBloomFilter<T> bloomFilter = redissonClient.getBloomFilter(name);

        // 如果过滤器不存在或未初始化，则进行初始化
        if (!bloomFilter.isExists()) {
            bloomFilter.tryInit(expectedInsertions, falsePositiveProbability);
            log.info(
                    "初始化布隆过滤器: name={}, expectedInsertions={}, fpp={}",
                    name,
                    expectedInsertions,
                    falsePositiveProbability);
        }

        return bloomFilter;
    }

    /** 添加元素到布隆过滤器 */
    public <T> boolean add(String name, T value, long expectedInsertions) {
        RBloomFilter<T> filter = getOrCreateFilter(name, expectedInsertions, 0.01);
        return filter.add(value);
    }

    /**
     * 判断元素是否可能存在
     *
     * @return true 表示可能存在，false 表示一定不存在
     */
    public <T> boolean mightContain(String name, T value, long expectedInsertions) {
        RBloomFilter<T> filter = getOrCreateFilter(name, expectedInsertions, 0.01);
        return filter.contains(value);
    }

    /** 删除布隆过滤器 (注意：布隆过滤器不支持安全删除单个元素) */
    public boolean deleteFilter(String name) {
        RBloomFilter<Object> filter = redissonClient.getBloomFilter(name);
        return filter.delete();
    }
}
