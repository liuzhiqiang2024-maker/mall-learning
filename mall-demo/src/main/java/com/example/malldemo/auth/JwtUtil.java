package com.example.malldemo.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;


@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expireMillis;
    public JwtUtil(@Value("${jwt.secret}")String secret,
                    @Value("${jwt.expire-minutes}")long expireMinutes){
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireMinutes*60L*1000L;
    }
    public String issue(Long userId,String username,String role){
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username",username)
                .claim("role",role)
                .issuedAt(now)
                .expiration(new Date(now.getTime()+expireMillis))
                .signWith(key)
                .compact();
    }
    /** 解析 token，成功返回 Claims（含 subject、username、role），无效或过期返回 null。 */
    public Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
