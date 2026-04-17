package com.ai.cloud.workflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

import com.ai.cloud.common.security.interceptor.DataScopeInterceptor;

/**
 * MyBatis-Plus 配置类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 1. 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));

        // 2. 数据权限拦截器
        interceptor.addInnerInterceptor(new DataScopeInterceptor());

        return interceptor;
    }
}
