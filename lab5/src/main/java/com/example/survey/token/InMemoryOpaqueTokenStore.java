package com.example.survey.token;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Отдельное объектное хранилище в памяти. Очищается при перезапуске. */
public class InMemoryOpaqueTokenStore implements OpaqueTokenStore {
    private final Map<String, OpaqueToken> tokens = new ConcurrentHashMap<>();

    @Override public void save(String hash, OpaqueToken token) { tokens.put(hash, token); }
    @Override public Optional<OpaqueToken> find(String hash) { return Optional.ofNullable(tokens.get(hash)); }
    @Override public void delete(String hash) { tokens.remove(hash); }
}
