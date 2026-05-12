package com.duoc.frontend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private static final String SECRET = "12345678901234567890123456789012";

    private final JwtUtil jwtUtil = new JwtUtil(SECRET);

    @Test
    void shouldValidateTokenAndExtractUsername() {
        String token = Jwts.builder()
                .setSubject("francisco")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(
                        Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)),
                        SignatureAlgorithm.HS256
                )
                .compact();

        assertTrue(jwtUtil.isValid(token));
        assertEquals("francisco", jwtUtil.extractUsername(token));
        assertFalse(jwtUtil.isValid("token-invalido"));
    }
}