package com.example.survey.token;

import java.time.Instant;

/** Данные о непрозрачном токене: в самой строке токена их нет. */
public record OpaqueToken(String username, TokenType type, Instant expiresAt) {}
