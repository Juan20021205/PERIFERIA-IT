package com.periferia.credibanco.card.backend.util;

import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.nio.charset.StandardCharsets;

public class JwtTestUtils {

    public static Key getTestKey() {
        String secret = "12345678901234567890123456789012";
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
