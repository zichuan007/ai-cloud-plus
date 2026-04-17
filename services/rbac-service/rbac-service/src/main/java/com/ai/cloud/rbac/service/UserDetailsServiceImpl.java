package com.ai.cloud.rbac.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ai.cloud.common.core.constants.Constants;
import com.ai.cloud.rbac.dao.entity.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户详细信息服务实现类
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final IUserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        try {
            User user = userService.findByUsername(username);

            if (user == null) {
                log.warn("尝试加载不存在的用户: {}", username);
                throw new UsernameNotFoundException("用户不存在: " + username);
            }

            // 检查用户状态
            if (Constants.STATUS_DISABLED.equals(user.getStatus())) {
                log.warn("尝试加载被禁用的用户: {}", username);
                throw new UsernameNotFoundException("账户已被禁用: " + username);
            }

            // 获取用户的角色信息
            List<String> roles = userService.findRoleCodesByUserId(user.getId());
            List<GrantedAuthority> authorities = new ArrayList<>();

            // 添加角色权限
            for (String role : roles) {
                authorities.add(new SimpleGrantedAuthority(Constants.ROLE_PREFIX + role));
            }

            // 添加权限信息
            List<String> permissions = userService.findPermissionsByUserId(user.getId());
            for (String permission : permissions) {
                authorities.add(new SimpleGrantedAuthority(permission));
            }

            log.debug("成功加载用户: {} 的详细信息", username);

            return new org.springframework.security.core.userdetails.User(
                    user.getUsername(),
                    user.getPassword(),
                    Constants.STATUS_ENABLED.equals(user.getStatus()), // enabled: 1 为启用，0 为禁用
                    true, // accountNonExpired
                    true, // credentialsNonExpired
                    true, // accountNonLocked
                    authorities);
        } catch (UsernameNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("加载用户 {} 时发生错误: ", username, e);
            throw new UsernameNotFoundException("加载用户信息失败: " + username, e);
        }
    }
}
