package com.setgreen.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.setgreen.config.AppProperties;
import com.setgreen.model.UserPrinciple;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Issues and validates HS512-signed login tokens. The secret comes from {@code app.jwt.secret}.
 */
@Component
public class JwtTokenProvider {

    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final int MIN_SECRET_BYTES = 64;

    private final SecretKey key;
    private final long expirationMillis;

    public JwtTokenProvider(AppProperties properties) {
        AppProperties.Jwt jwt = properties.jwt();
        if (jwt == null || jwt.secret() == null || jwt.secret().getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "app.jwt.secret (JWT_SECRET) must be set to at least " + MIN_SECRET_BYTES + " bytes");
        }
        this.key = Keys.hmacShaKeyFor(jwt.secret().getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = jwt.expiration().toMillis();
    }

    public String generateToken(Authentication authentication) {
        UserPrinciple user = (UserPrinciple) authentication.getPrincipal();
        Date now = new Date();
        return Jwts.builder()
                .subject(Long.toString(user.getId()))
                .claim("id", Long.toString(user.getId()))
                .claim("username", user.getUsername())
                .claim("fullName", user.getName())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMillis))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            parse(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Rejected JWT: {}", ex.getMessage());
            return false;
        }
    }

    public Long getUserIdFromJWT(String token) {
        return Long.parseLong(parse(token).getSubject());
    }

    private Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
