package com.example.survey.token;

import org.jose4j.jwa.AlgorithmConstraints;
import org.jose4j.jws.AlgorithmIdentifiers;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.MalformedClaimException;
import org.jose4j.jwt.NumericDate;
import org.jose4j.jwt.consumer.InvalidJwtException;
import org.jose4j.jwt.consumer.JwtConsumer;
import org.jose4j.jwt.consumer.JwtConsumerBuilder;
import org.jose4j.keys.HmacKey;
import org.jose4j.lang.JoseException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class JwtService {
    public record Issued(String token, Instant expiresAt) {}

    private final HmacKey key;
    private final JwtConsumer consumer;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public JwtService(String ownerName, Duration accessTtl, Duration refreshTtl) {
        this.key = new HmacKey(deriveKey(ownerName));
        this.accessTtl = accessTtl;
        this.refreshTtl = refreshTtl;
        this.consumer = new JwtConsumerBuilder()
            .setVerificationKey(key)
            .setJwsAlgorithmConstraints(AlgorithmConstraints.ConstraintType.PERMIT,
                                        AlgorithmIdentifiers.HMAC_SHA256)
            .setRequireSubject()
            .setRequireJwtId()
            .setRequireIssuedAt()
            .setRequireExpirationTime()
            .build();
    }

    // Требование задания: имя, расширенное повторами до 32 байт
    static byte[] deriveKey(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("Set JWT_OWNER_NAME (app.jwt.owner-name)");
        }
        byte[] source = name.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[32];
        for (int i = 0; i < result.length; i++) result[i] = source[i % source.length];
        return result;
    }

    public Issued createAccess(String username) { return create(username, TokenType.ACCESS, accessTtl); }

    public Issued createRefresh(String username) { return create(username, TokenType.REFRESH, refreshTtl); }

    /** Возвращает владельца (sub) действительного access-токена. */
    public String validateAccess(String token) { return validate(token, TokenType.ACCESS); }

    /** Возвращает владельца (sub) действительного refresh-токена. */
    public String validateRefresh(String token) { return validate(token, TokenType.REFRESH); }

    private Issued create(String username, TokenType type, Duration ttl) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expires = now.plusSeconds(ttl.toSeconds());
        JwtClaims claims = new JwtClaims();
        claims.setSubject(username);
        claims.setJwtId(UUID.randomUUID().toString());
        claims.setIssuedAt(NumericDate.fromSeconds(now.getEpochSecond()));
        claims.setExpirationTime(NumericDate.fromSeconds(expires.getEpochSecond()));
        claims.setStringClaim("type", type.name().toLowerCase());

        JsonWebSignature jws = new JsonWebSignature();
        jws.setPayload(claims.toJson());
        jws.setAlgorithmHeaderValue(AlgorithmIdentifiers.HMAC_SHA256);
        jws.setKey(key);
        try {
            return new Issued(jws.getCompactSerialization(), expires);
        } catch (JoseException e) {
            throw new IllegalStateException("Cannot sign token", e);
        }
    }

    private String validate(String token, TokenType expected) {
        try {
            JwtClaims claims = consumer.processToClaims(token);
            if (!expected.name().toLowerCase().equals(claims.getStringClaimValue("type"))) {
                throw new InvalidTokenException("Wrong token type");
            }
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) throw new InvalidTokenException("No subject");
            return subject;
        } catch (InvalidJwtException | MalformedClaimException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }
}
