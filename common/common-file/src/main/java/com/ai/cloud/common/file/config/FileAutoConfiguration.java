package com.ai.cloud.common.file.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 文件处理自动配置 只要引入了 common-file 模块，就会自动扫描相关工具类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
@Configuration
@ComponentScan(basePackages = "com.ai.cloud.common.file")
public class FileAutoConfiguration {}
