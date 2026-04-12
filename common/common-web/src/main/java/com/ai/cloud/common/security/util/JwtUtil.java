package com.ai.cloud.common.security.util;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;

/** JWT工具类 - 提供统一的JWT生成、验证和解析功能 */
@Component
public class JwtUtil {

    @Value(
            "${jwt.secret:022bdc63c3c5a45879ee6581508b9d03adfec4a4658c0ab3d722e50c91a351c42c231cf43bb8f86998202bd301ec52239a74fc0c9a9aeccce604743367c9646b}")
    private String jwtSecret;

    @Value("${jwt.expire:7200}") // 默认2小时（秒）
    private Long jwtExpirationSec;

    @Value("${jwt.expiration:7200000}") // 默认2小时（毫秒，兼容旧配置）
    private Long jwtExpirationMs;

    @Value("${jwt.refresh-expire:604800}") // Refresh Token 默认 7 天（秒）
    private Long refreshExpirationSec;

    /**
     * 获取过期时间（毫秒） 优先使用毫秒配置，否则使用秒配置转换
     *
     * @return 过期时间（毫秒）
     */
    private long getExpirationMillis() {
        if (jwtExpirationMs != null && jwtExpirationMs > 10000) {
            return jwtExpirationMs;
        }
        if (jwtExpirationSec != null) {
            return jwtExpirationSec * 1000;
        }
        return 7200000L;
    }

    /**
     * 生成JWT token
     *
     * @param username 用户名
     * @return token
     */
    public String generateToken(String username) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + getExpirationMillis());

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 生成包含用户ID等额外信息的JWT token
     *
     * @param username 用户名
     * @param userId 用户ID
     * @return token
     */
    public String generateTokenWithClaims(String username, Long userId) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + getExpirationMillis());

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 生成包含完整用户信息的JWT token
     *
     * @param username 用户名
     * @param userId 用户ID
     * @param deptId 部门ID
     * @param isAdmin 是否管理员
     * @return token
     */
    public String generateTokenWithFullClaims(
            String username, Long userId, Long deptId, Boolean isAdmin) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + getExpirationMillis());

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("deptId", deptId)
                .claim("isAdmin", isAdmin)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 生成 Refresh Token (长效，用于刷新 Access Token)
     *
     * @param username 用户名
     * @param userId 用户ID
     * @return refresh token
     */
    public String generateRefreshToken(String username, Long userId) {
        Date now = new Date();
        // Refresh Token 默认 7 天
        long expirationMillis =
                refreshExpirationSec != null ? refreshExpirationSec * 1000 : 604800000L;
        Date expiryDate = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("type", "refresh")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 从token中获取用户名
     *
     * @param token token
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {

        Claims claims = parseClaims(token);
        return claims.getSubject();
    }

    /**
     * 从token中获取用户ID
     *
     * @param token token
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {

        Claims claims = parseClaims(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 验证token是否有效
     *
     * @param token token
     * @return 是否有效
     */
    public boolean validateToken(String token) {

        try {
            parseClaims(token);
            return true;
        } catch (MalformedJwtException ex) {
            // 无效的JWT格式
        } catch (ExpiredJwtException ex) {
            // JWT已过期
        } catch (UnsupportedJwtException ex) {
            // 不支持的JWT
        } catch (IllegalArgumentException ex) {
            // JWT为空
        }
        return false;
    }

    /**
     * 从token中获取过期时间
     *
     * @param token token
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token) {

        Claims claims = parseClaims(token);
        return claims.getExpiration();
    }

    /**
     * 解析JWT token中的Claims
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
     * 判断token是否已过期
     *
     * @param token token
     * @return 是否已过期
     */
    public boolean isTokenExpired(String token) {

        Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * 获取token剩余有效时间（毫秒）
     *
     * @param token token
     * @return 剩余时间（毫秒）
     */
    public long getTokenRemainingTime(String token) {

        Date expiration = getExpirationDateFromToken(token);
        long remainingTime = expiration.getTime() - System.currentTimeMillis();
        return Math.max(0, remainingTime); // 确保不返回负数
    }

    /**
     * 检查token是否即将过期（在给定的时间阈值内）
     *
     * @param token token
     * @param thresholdMillis 剩余时间阈值（毫秒），低于此值认为即将过期
     * @return 是否即将过期
     */
    public boolean isTokenExpiringSoon(String token, long thresholdMillis) {

        if (!validateToken(token)) {
            return true; // 无效token视为即将过期
        }

        long remainingTime = getTokenRemainingTime(token);
        return remainingTime < thresholdMillis;
    }

    /**
     * 检查token是否即将过期（使用默认阈值）
     *
     * @param token token
     * @return 是否即将过期
     */
    public boolean isTokenExpiringSoon(String token) {

        return isTokenExpiringSoon(token, 300000); // 默认阈值5分钟（毫秒）
    }

    /**
     * 获取签名密钥
     *
     * @return 密钥
     */
    private SecretKey getSignKey() {

        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }
}
