package com.ai.cloud.common.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 通用核心自动配置类
 * 启用 AspectJ 自动代理
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class CoreAutoConfiguration {
    // Sleuth 已接管分布式追踪，移除旧版 Brave 手动配置
}
