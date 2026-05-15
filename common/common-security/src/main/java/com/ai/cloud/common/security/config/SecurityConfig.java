package com.ai.cloud.common.security.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.ai.cloud.common.security.filter.GatewayAuthFilter;
import com.ai.cloud.common.security.handler.AccessDeniedHandlerImpl;
import com.ai.cloud.common.security.handler.AuthenticationEntryPointHandler;

/**
 * 通用安全配置类 可在各个微服务中导入此配置以实现统一的安全策略 白名单路径通过 security.permit-all-patterns 配置注入，各服务自行声明
 *
 * <p>仅在 Servlet 环境下生效，网关（WebFlux）不加载此配置
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
@Configuration
@EnableWebSecurity
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class SecurityConfig {

    private final AuthenticationEntryPointHandler authenticationEntryPointHandler;
    private final AccessDeniedHandlerImpl accessDeniedHandler;

    @Value("${security.permit-all-patterns:/actuator/**}")
    private String[] permitAllPatterns;

    public SecurityConfig(
            AuthenticationEntryPointHandler authenticationEntryPointHandler,
            AccessDeniedHandlerImpl accessDeniedHandler) {

        this.authenticationEntryPointHandler = authenticationEntryPointHandler;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig)
            throws Exception {

        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(
                        exception ->
                                exception
                                        .authenticationEntryPoint(authenticationEntryPointHandler)
                                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(
                        authz -> {
                            for (String pattern : permitAllPatterns) {
                                authz.requestMatchers(new AntPathRequestMatcher(pattern.trim()))
                                        .permitAll();
                            }
                            authz.anyRequest().authenticated();
                        })
                .addFilterBefore(gatewayAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public GatewayAuthFilter gatewayAuthFilter() {
        return new GatewayAuthFilter();
    }

    /** UserDetailsService Bean - 仅用于开发/测试环境 */
    @Bean
    @ConditionalOnMissingBean
    @org.springframework.context.annotation.Profile("dev")
    public UserDetailsService userDetailsService() {
        // 开发环境默认实现，允许应用在没有具体实现时正常启动
        // 生产环境应由具体业务服务覆盖此 Bean
        PasswordEncoder encoder = passwordEncoder();
        return username -> {
            if ("admin".equals(username)) {
                return User.withUsername("admin")
                        .password(encoder.encode("admin"))
                        .roles("ADMIN")
                        .build();
            }
            throw new UsernameNotFoundException("User not found: " + username);
        };
    }
}
