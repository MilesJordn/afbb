package com.example.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.time.Duration;

@Component
public class JwtTokenProvider {
    private final SecretKey key;
    private final long accessMillis;
    private final long refreshMillis;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.accessMinutes}") long accessMinutes,
            @Value("${app.jwt.refreshDays}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessMillis = Duration.ofMinutes(accessMinutes).toMillis();
        this.refreshMillis = Duration.ofDays(refreshDays).toMillis();
    }

    public String generateAccessToken(String username) {
        return generateToken(username, accessMillis);
    }

    public String generateRefreshToken(String username) {
        return generateToken(username, refreshMillis);
    }

    private String generateToken(String username, long validityMillis) {
        final Date now = new Date();
        final Date expiry = new Date(now.getTime() + validityMillis);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS512) // Changed to HS512
                .compact();
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean isValid(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}