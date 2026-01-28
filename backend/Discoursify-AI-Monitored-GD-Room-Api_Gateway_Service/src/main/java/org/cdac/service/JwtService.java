package org.cdac.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Base64;

@Service
public class JwtService {

    private final Key key;

    public JwtService(@Value("${JWT_SECRET:}") String secret) {
        if (secret == null || secret.isBlank()) {
            this.key = null;
        } else {
            byte[] decoded = Base64.getDecoder().decode(secret);
            this.key = Keys.hmacShaKeyFor(decoded);
            System.out.println("JWT key loaded: " + (this.key != null));
        }
    }

    public boolean validate(String token) {
        try {
            if (key == null) return false;
            Jwts.parserBuilder()
                    .setAllowedClockSkewSeconds(30)
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims parse(String token) {
        if (key == null) throw new IllegalStateException("JWT secret not configured");
        return Jwts.parserBuilder()
                .setAllowedClockSkewSeconds(30)
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}