package com.example.survey.token;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Сравнение JWT и Opaque. Opaque здесь хранится в памяти, поэтому проверка
 * не включает обращение к сети или БД.
 */
class TokenPerformanceTest {
    private static final int WARMUP = 20_000;
    private static final int COUNT = 50_000;

    @Test
    void compare() throws IOException {
        Duration ttl = Duration.ofMinutes(15);
        JwtService jwt = new JwtService("test-owner", ttl, ttl);
        OpaqueTokenService opaque = new OpaqueTokenService(new InMemoryOpaqueTokenStore());

        Supplier<String> jwtCreate = () -> jwt.createAccess("ivan").token();
        Supplier<String> opaqueCreate = () -> opaque.create("ivan", TokenType.ACCESS, ttl);
        Consumer<String> jwtCheck = t -> assertEquals("ivan", jwt.validateAccess(t));
        Consumer<String> opaqueCheck = t -> assertEquals("ivan", opaque.validate(t, TokenType.ACCESS));

        measure(WARMUP, jwtCreate, jwtCheck);
        measure(WARMUP, opaqueCreate, opaqueCheck);
        double[] j = measure(COUNT, jwtCreate, jwtCheck);
        double[] o = measure(COUNT, opaqueCreate, opaqueCheck);

        String report = String.format(
            "| Токен | Выдача, мкс | Проверка, мкс | Длина, символов |%n|---|---|---|---|%n"
            + "| JWT HS256 | %.2f | %.2f | %.0f |%n| Opaque (в памяти) | %.2f | %.2f | %.0f |%n",
            j[0], j[1], j[2], o[0], o[1], o[2]);
        System.out.println(report);
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "token-performance.md"), report);
    }

    private static double[] measure(int count, Supplier<String> create, Consumer<String> check) {
        String[] tokens = new String[count];
        long start = System.nanoTime();
        for (int i = 0; i < count; i++) tokens[i] = create.get();
        long created = System.nanoTime();
        for (String t : tokens) check.accept(t);
        long checked = System.nanoTime();
        return new double[] {(created - start) / 1000.0 / count, (checked - created) / 1000.0 / count, tokens[0].length()};
    }
}
