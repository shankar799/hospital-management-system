package com.hms.appointment_service.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

@Component
public class JwtUtil {
    @Value("${security.jwt.secret}")
    private String secret;

    private Key key() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes);
    }

    public Jws<Claims> parseClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);
    }

    public String extractUsername(String token) {
        return parseClaims(token).getBody().getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Object roles = parseClaims(token).getBody().get("roles");
        if (roles instanceof List) return (List<String>) roles;
        return List.of();
    }

    public Long extractUserIdIfExists(String token) {
        Object id = parseClaims(token).getBody().get("userId");
        if (id == null) return null;
        if (id instanceof Number) return ((Number) id).longValue();
        try { return Long.valueOf(id.toString()); } catch (Exception e) { return null; }
    }
}
