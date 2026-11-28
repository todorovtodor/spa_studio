package com.spawellness.service;

import com.spawellness.enums.Role;
import com.spawellness.model.User;
import com.spawellness.security.AuthUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);
    private static final String RESET_TYPE = "reset_password";

    private final SecretKey secretKey;

    public JwtService(@Value("${app.jwt.secret:}") String secret) {
        if (secret.isBlank()) {
            // ponytail: tokens die on restart without JWT_SECRET; fine for dev, set it in any real deployment
            logger.warn("JWT_SECRET is not set - using a random key, all tokens become invalid on restart");
            secretKey = Jwts.SIG.HS256.key().build();
        } else {
            secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); // needs >= 32 bytes
        }
    }

    public String generateToken(User user) {
        long expirationMillis = 1000 * 60 * 60 * 10;

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .claim("name", user.getName())
                .claim("id", user.getId())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String generateResetPasswordToken(User user) {
        long expirationMillis = 1000 * 60 * 15;

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("type", RESET_TYPE)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return parseToken(token).getPayload().getSubject();
    }

    public boolean isResetPasswordToken(String token) {
        return RESET_TYPE.equals(parseToken(token).getPayload().get("type", String.class));
    }

    /** Only login tokens authenticate API calls; a password-reset token is rejected here. */
    public AuthUser parseAuthUser(String token) {
        Claims claims = parseToken(token).getPayload();
        if (claims.get("type") != null || claims.get("role") == null || claims.get("id") == null) {
            throw new JwtException("Not a login token");
        }
        return new AuthUser(((Number) claims.get("id")).longValue(), claims.getSubject(),
                Role.valueOf(claims.get("role", String.class)));
    }

    private Jws<Claims> parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token);
    }
}
