package com.ai.cloud.rbac.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ai.cloud.common.cache.bloom.BloomFilterUtil;
import com.ai.cloud.rbac.common.CacheConstants;
import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 布隆过滤器初始化器 服务启动时，将数据库中所有已存在的用户名加载到布隆过滤器中，防止正常用户被误拦截
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BloomFilterInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BloomFilterUtil bloomFilterUtil;

    @Override
    public void run(String... args) {
        log.info("开始初始化用户布隆过滤器...");
        try {
            List<User> allUsers = userMapper.selectList(null);
            if (allUsers != null && !allUsers.isEmpty()) {
                for (User user : allUsers) {
                    bloomFilterUtil.add(
                            CacheConstants.USER_BLOOM_FILTER, user.getUsername(), 100000);
                }
                log.info("用户布隆过滤器初始化完成，共加载 {} 个用户", allUsers.size());
            } else {
                log.info("数据库中暂无用户，跳过布隆过滤器初始化");
            }
        } catch (Exception e) {
            log.error("用户布隆过滤器初始化失败", e);
        }
    }
}
