package com.gestion.security;

import com.gestion.entity.Agent;
import com.gestion.entity.Permission;
import com.gestion.entity.Role;
import com.gestion.entity.Succursale;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${jwt.secret:gestion-api-development-secret-key-change-me-please}") String secret,
            @Value("${jwt.expiration-ms:86400000}") long expirationMillis) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(Agent agent, Succursale succursale) {
        Instant now = Instant.now();
        Role role = agent.getRole();
        List<String> permissions = (role.getPermissions() == null ? Collections.<Permission>emptySet() : role.getPermissions()).stream()
                .filter(permission -> Boolean.TRUE.equals(permission.getActif()))
                .map(permission -> permission.getCode())
                .toList();

        Map<String, Object> claims = new HashMap<>();
        claims.put("agentId", agent.getId());
        claims.put("codeAgent", agent.getCodeAgent());
        claims.put("role", role.getCode());
        claims.put("permissions", permissions);
        claims.put("succursaleId", succursale.getId());
        claims.put("succursaleCode", succursale.getCodeSuccursale());
        claims.put("succursaleNom", succursale.getNom());

        return Jwts.builder()
                .subject(agent.getLogin())
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMillis)))
                .signWith(secretKey)
                .compact();
    }

    public String extractLogin(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }

    public List<String> extractPermissions(String token) {
        Object permissions = extractClaims(token).get("permissions");

        if (permissions instanceof List<?> permissionsList) {
            return permissionsList.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .toList();
        }

        return Collections.emptyList();
    }

    public Long extractAgentId(String token) {
        return extractLongClaim(token, "agentId");
    }

    public Long extractSuccursaleId(String token) {
        return extractLongClaim(token, "succursaleId");
    }

    public long getExpirationMillis() {
        return expirationMillis;
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Long extractLongClaim(String token, String claimName) {
        Object value = extractClaims(token).get(claimName);

        if (value instanceof Number number) {
            return number.longValue();
        }

        if (value instanceof String stringValue && !stringValue.isBlank()) {
            return Long.valueOf(stringValue);
        }

        return null;
    }
}
