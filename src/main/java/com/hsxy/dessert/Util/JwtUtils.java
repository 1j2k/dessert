package com.hsxy.dessert.Util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

public class JwtUtils {

    // ✅ 使用 Keys.hmacShaKeyFor() 安全包装原始密钥（支持任意字符）
    // JwtUtils.java
    private static final String SECRET = "your_strong_secret_key_123!@#_must_be_at_least_32_chars_long";
    // 长度：64 字符 → 512 bits，完全安全
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET.getBytes());
    private static final long EXPIRATION = 86400000; // 24小时

    public static String generateToken(String username, Map<String, Object> claims) {
        return Jwts.builder()
                .setSubject(username)
                .addClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256) // ✅ 使用 SecretKey 对象
                .compact();
    }

    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY) // ✅ 使用 SecretKey
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String extractUsername(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY) // ✅ 使用 SecretKey
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }
}