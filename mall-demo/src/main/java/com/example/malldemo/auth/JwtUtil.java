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
    public String issue(Long userId,String username){
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username",username)
                .issuedAt(now)
                .expiration(new Date(now.getTime()+expireMillis))
                .signWith(key)
                .compact();
    }
    public Long resolveUserId(String token){
        try{
            Claims claims=Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Long.valueOf(claims.getSubject());
        }catch (JwtException|IllegalArgumentException e){
            return null;
        }
    }
}
