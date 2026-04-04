package com.ai.cloud.common.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.ai.cloud.common.security.filter.UnifiedJwtFilter;
import com.ai.cloud.common.security.handler.AccessDeniedHandlerImpl;
import com.ai.cloud.common.security.handler.AuthenticationEntryPointHandler;

import lombok.RequiredArgsConstructor;

/** 通用安全配置类 可在各个微服务中导入此配置以实现统一的安全策略 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final UnifiedJwtFilter unifiedJwtFilter;
    private final AuthenticationEntryPointHandler authenticationEntryPointHandler;
    private final AccessDeniedHandlerImpl accessDeniedHandler;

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
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(
                        exception ->
                                exception
                                        .authenticationEntryPoint(authenticationEntryPointHandler)
                                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(
                        authz ->
                                authz.requestMatchers(
                                                new AntPathRequestMatcher("/auth/login", "POST"))
                                        .permitAll()
                                        .requestMatchers(
                                                new AntPathRequestMatcher("/auth/register", "POST"))
                                        .permitAll()
                                        .requestMatchers(
                                                new AntPathRequestMatcher("/auth/refresh", "POST"))
                                        .authenticated()
                                        .requestMatchers(
                                                new AntPathRequestMatcher("/auth/logout", "POST"))
                                        .authenticated()
                                        .anyRequest()
                                        .authenticated())
                .addFilterBefore(unifiedJwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOriginPattern("*"); // 允许所有来源，生产环境建议具体指定
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /** UserDetailsService Bean - 用于 JWT 过滤器验证用户 这个 Bean 需要由具体的微服务实现提供 */
    @Bean
    public UserDetailsService userDetailsService() {
        // 这里应该由具体的服务实现提供用户详情服务
        // 在 RBAC 服务中需要实现 UserDetailsService 接口
        throw new UnsupportedOperationException(
                "UserDetailsService must be implemented by the specific service");
    }
}
