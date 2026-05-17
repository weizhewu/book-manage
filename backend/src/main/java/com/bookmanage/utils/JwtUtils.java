package com.bookmanage.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * <p>
 * 用于生成、解析和验证JSON Web Token（JWT）。
 * 在用户登录成功后生成token，后续请求通过token进行身份认证。
 * token中存储用户ID、用户名和角色信息，用于权限控制。
 * </p>
 *
 * <p>
 * 配置项（在application.yml中配置）：
 * <ul>
 *     <li>jwt.secret-key - JWT签名密钥</li>
 *     <li>jwt.expiration - token过期时间（毫秒）</li>
 * </ul>
 * </p>
 */
@Component
public class JwtUtils {

    /**
     * JWT签名密钥，从配置文件中读取
     */
    @Value("${jwt.secret-key}")
    private String secretKey;

    /**
     * token过期时间（毫秒），从配置文件中读取
     */
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成JWT令牌
     * <p>
     * 将用户ID、用户名和角色信息存入token的Claims中，
     * 设置签发时间和过期时间，使用HS256算法签名。
     * </p>
     *
     * @param id       用户ID
     * @param username 用户名
     * @param role     用户角色（admin-管理员，user-普通用户）
     * @return 生成的JWT令牌字符串
     */
    public String generateToken(Long id, String username, String role) {
        // 创建Claims载荷，存储用户信息
        Map<String, Object> claims = new HashMap<>(4);
        claims.put("id", id);
        claims.put("username", username);
        claims.put("role", role);

        // 当前时间
        Date now = new Date();
        // 过期时间
        Date expireDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                // 设置自定义载荷
                .setClaims(claims)
                // 设置主题为用户名
                .setSubject(username)
                // 设置签发时间
                .setIssuedAt(now)
                // 设置过期时间
                .setExpiration(expireDate)
                // 使用HS256算法和密钥进行签名
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    /**
     * 解析JWT令牌，获取Claims载荷
     * <p>
     * 使用密钥对token进行验证和解析，如果token无效或已过期将抛出异常。
     * </p>
     *
     * @param token JWT令牌字符串
     * @return Claims载荷对象，包含用户信息
     * @throws io.jsonwebtoken.ExpiredJwtException     token已过期时抛出
     * @throws io.jsonwebtoken.SignatureException       签名验证失败时抛出
     * @throws io.jsonwebtoken.MalformedJwtException   token格式错误时抛出
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                // 设置签名密钥
                .setSigningKey(secretKey)
                // 解析token
                .parseClaimsJws(token)
                // 获取载荷
                .getBody();
    }

    /**
     * 从token中获取用户ID
     *
     * @param token JWT令牌字符串
     * @return 用户ID
     */
    public Long getIdFromToken(String token) {
        Claims claims = parseToken(token);
        // Claims中存储的数字类型会被解析为Integer，需要转换为Long
        return Long.valueOf(claims.get("id").toString());
    }

    /**
     * 从token中获取用户名
     *
     * @param token JWT令牌字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    /**
     * 从token中获取用户角色
     *
     * @param token JWT令牌字符串
     * @return 用户角色（admin或user）
     */
    public String getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }

    /**
     * 判断token是否已过期
     *
     * @param token JWT令牌字符串
     * @return true-已过期，false-未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            Date expirationDate = claims.getExpiration();
            // 过期时间在当前时间之前，则表示已过期
            return expirationDate.before(new Date());
        } catch (Exception e) {
            // 解析失败视为已过期
            return true;
        }
    }
}
