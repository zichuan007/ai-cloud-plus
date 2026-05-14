package com.ai.cloud.rbac.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

import com.ai.cloud.common.security.interceptor.DataScopeInterceptor;

/**
 * MyBatis-Plus 配置类 配置分页插件等全局设置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 分页插件配置
     *
     * @return MybatisPlusInterceptor
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {

        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 1. 添加 MySQL 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        // 2. 添加数据权限拦截器
        interceptor.addInnerInterceptor(new DataScopeInterceptor());
        return interceptor;
    }
}
