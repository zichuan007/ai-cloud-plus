package com.ai.cloud.rbac.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 主页控制器 提供服务欢迎页API接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@RestController
public class HomeController {

    @GetMapping({"/", "/index", "/home"})
    public String home() {
        return "Welcome to AI Cloud Plus RBAC Service!";
    }
}
