package com.periferia.credibanco.card.backend.security.jwt;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Component
public class JwtTokenProvider {
    @Autowired
    private JwtKeyProvider keyProvider;

    public String generateToken(String clientId) {
        return Jwts.builder().setSubject(clientId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 10))
                .signWith(keyProvider.getSigningKey())
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(keyProvider.getSigningKey())
                    .build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getSubject(String token) {
        return Jwts.parserBuilder().setSigningKey(keyProvider.getSigningKey())
                .build().parseClaimsJws(token).getBody().getSubject();
    }

    public void setKeyProvider(JwtKeyProvider keyProvider) {
        this.keyProvider = keyProvider;
    }
}
