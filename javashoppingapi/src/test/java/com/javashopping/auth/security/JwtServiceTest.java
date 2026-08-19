package com.javashopping.auth.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.javashopping.common.enums.StatusEnum;
import io.jsonwebtoken.Claims;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void shouldGenerateAndParseToken() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("javashopping-phase1-secret-key-for-tests-only-2026");
        properties.setExpiresInSeconds(7200);
        JwtService jwtService = new JwtService(properties);
        AuthenticatedUser user = new AuthenticatedUser(
                1L,
                "admin",
                "超级管理员",
                "hash",
                "salt",
                StatusEnum.ENABLE,
                List.of("ADMIN")
        );

        String token = jwtService.generateToken(user);
        Claims claims = jwtService.parseToken(token);

        assertFalse(token.isBlank());
        assertEquals("admin", claims.getSubject());
        assertEquals(1, claims.get("uid", Integer.class));
    }
}
