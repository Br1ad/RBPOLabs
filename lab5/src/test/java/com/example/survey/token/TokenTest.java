package com.example.survey.token;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class TokenTest {
    private final JwtService jwt = new JwtService("test-owner", Duration.ofMinutes(15), Duration.ofDays(7));
    private final OpaqueTokenService opaque = new OpaqueTokenService(new InMemoryOpaqueTokenStore());

    @Test
    void jwtTypesAreNotInterchangeable() {
        String access = jwt.createAccess("ivan").token();
        String refresh = jwt.createRefresh("ivan").token();
        assertEquals("ivan", jwt.validateAccess(access));
        assertEquals("ivan", jwt.validateRefresh(refresh));
        assertThrows(InvalidTokenException.class, () -> jwt.validateAccess(refresh));
        assertThrows(InvalidTokenException.class, () -> jwt.validateRefresh(access));
    }

    @Test
    void everyIssueIsUnique() {
        assertNotEquals(jwt.createRefresh("ivan").token(), jwt.createRefresh("ivan").token());
    }

    @Test
    void foreignSignatureAndExpiredTokenAreRejected() {
        JwtService other = new JwtService("other-owner", Duration.ofMinutes(15), Duration.ofDays(7));
        JwtService expired = new JwtService("test-owner", Duration.ofSeconds(-60), Duration.ofSeconds(-60));
        assertThrows(InvalidTokenException.class, () -> jwt.validateAccess(other.createAccess("ivan").token()));
        assertThrows(InvalidTokenException.class, () -> jwt.validateAccess(expired.createAccess("ivan").token()));
        assertThrows(InvalidTokenException.class, () -> jwt.validateAccess("garbage"));
    }

    @Test
    void keyIsExactly32Bytes() {
        assertArrayEquals("abcabcabcabcabcabcabcabcabcabcab".getBytes(), JwtService.deriveKey("abc"));
    }

    @Test
    void opaqueTokenLifecycle() {
        String token = opaque.create("ivan", TokenType.ACCESS, Duration.ofMinutes(1));
        assertEquals("ivan", opaque.validate(token, TokenType.ACCESS));
        assertThrows(InvalidTokenException.class, () -> opaque.validate(token, TokenType.REFRESH));
        opaque.revoke(token);
        assertThrows(InvalidTokenException.class, () -> opaque.validate(token, TokenType.ACCESS));
        String old = opaque.create("ivan", TokenType.ACCESS, Duration.ofSeconds(-1));
        assertThrows(InvalidTokenException.class, () -> opaque.validate(old, TokenType.ACCESS));
    }
}
