package com.example.survey.token;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

public class OpaqueTokenService {
    private final OpaqueTokenStore store;
    private final SecureRandom random = new SecureRandom();

    public OpaqueTokenService(OpaqueTokenStore store) { this.store = store; }

    public String create(String username, TokenType type, Duration ttl) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        store.save(hash(token), new OpaqueToken(username, type, Instant.now().plus(ttl)));
        return token;
    }

    /** Возвращает владельца действительного токена нужного типа. */
    public String validate(String token, TokenType expected) {
        OpaqueToken data = store.find(hash(token))
            .orElseThrow(() -> new InvalidTokenException("Unknown token"));
        if (data.type() != expected || !data.expiresAt().isAfter(Instant.now())) {
            throw new InvalidTokenException("Invalid token");
        }
        return data.username();
    }

    public void revoke(String token) { store.delete(hash(token)); }

    // В хранилище лежит только хеш: утечка хранилища не раскрывает токены
    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
