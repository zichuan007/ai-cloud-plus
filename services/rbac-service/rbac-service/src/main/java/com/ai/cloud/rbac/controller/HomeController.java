package com.ai.cloud.rbac.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.cloud.rbac.dao.entity.User;
import com.ai.cloud.rbac.dao.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 主页控制器 提供服务欢迎页API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
@RequiredArgsConstructor
public class HomeController {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping({"/", "/index", "/home"})
    public String home() {
        return "Welcome to AI Cloud Plus RBAC Service!";
    }

    @PostMapping("/init-admin")
    public String initAdmin() {
        User existing = userMapper.selectByUsername("admin");
        if (existing != null) {
            return "Admin user already exists";
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setNickname("系统管理员");
        admin.setEmail("admin@aicloud.com");
        admin.setPhone("13800000000");
        admin.setStatus(1);
        userMapper.insert(admin);
        return "Admin user created successfully, password: admin123";
    }
}
