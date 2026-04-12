package com.ai.cloud.common.validation.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ai.cloud.common.validation.validator.EnumValueValidator;
import com.ai.cloud.common.validation.validator.IdCardValidator;
import com.ai.cloud.common.validation.validator.PhoneValidator;

/**
 * 校验自动配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
@Configuration
public class ValidationAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PhoneValidator phoneValidator() {
        return new PhoneValidator();
    }

    @Bean
    @ConditionalOnMissingBean
    public IdCardValidator idCardValidator() {
        return new IdCardValidator();
    }

    @Bean
    @ConditionalOnMissingBean
    public EnumValueValidator enumValueValidator() {
        return new EnumValueValidator();
    }
}
