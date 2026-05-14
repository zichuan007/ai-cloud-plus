package com.ai.cloud.wechat.oas.config;

import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * 微信公众号服务 UserDetailsService 实现 用于 JWT 过滤器验证用户身份
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-11
 */
@Configuration
public class WechatOaUserDetailsService {

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            // 开发环境：简单实现，允许任何用户名通过
            // 生产环境应调用 RBAC 服务验证用户
            return new User(
                    username,
                    "",
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
        };
    }
}
