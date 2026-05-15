package com.ai.cloud.common.security.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.ai.cloud.common.security.config.JwtConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

/**
 * JWT 工具类 - 提供统一的 JWT 生成、验证和解析功能
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtConfig jwtConfig;

    /**
     * 生成包含用户 ID 的 Access Token
     *
     * @param username 用户名
     * @param userId 用户 ID
     * @return token
     */
    public String generateTokenWithClaims(String username, Long userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtConfig.getExpirationInMillis());

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 生成包含完整用户信息的 Access Token
     *
     * @param username 用户名
     * @param userId 用户 ID
     * @param deptId 部门 ID
     * @param isAdmin 是否管理员
     * @param dataScope 数据权限范围 (1=全部, 2=本部门及下级, 3=本部门, 4=仅本人, 5=自定义)
     * @return token
     */
    public String generateTokenWithFullClaims(
            String username, Long userId, Long deptId, Boolean isAdmin, Integer dataScope) {
        return generateTokenWithFullClaims(username, userId, deptId, isAdmin, dataScope, null);
    }

    /**
     * 生成包含完整用户信息和角色列表的 Access Token
     *
     * @param username 用户名
     * @param userId 用户 ID
     * @param deptId 部门 ID
     * @param isAdmin 是否管理员
     * @param dataScope 数据权限范围
     * @param roles 角色编码列表
     * @return token
     */
    public String generateTokenWithFullClaims(
            String username,
            Long userId,
            Long deptId,
            Boolean isAdmin,
            Integer dataScope,
            List<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtConfig.getExpirationInMillis());

        var builder =
                Jwts.builder()
                        .setSubject(username)
                        .claim("userId", userId)
                        .claim("deptId", deptId)
                        .claim("isAdmin", isAdmin)
                        .claim("dataScope", dataScope);

        if (roles != null && !roles.isEmpty()) {
            builder.claim("roles", String.join(",", roles));
        }

        return builder.setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 从 token 中获取用户 ID
     *
     * @param token token
     * @return 用户 ID
     */
    public Long getUserIdFromToken(String token) {
        return parseClaims(token).get("userId", Long.class);
    }

    /**
     * 解析 JWT token 中的 Claims
     *
     * @param token token
     * @return Claims
     */
    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 获取 token 剩余有效时间（毫秒）
     *
     * @param token token
     * @return 剩余时间（毫秒）
     */
    public long getTokenRemainingTime(String token) {
        Date expiration = parseClaims(token).getExpiration();
        return Math.max(0, expiration.getTime() - System.currentTimeMillis());
    }

    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}
