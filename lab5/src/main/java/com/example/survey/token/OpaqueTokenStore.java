package com.example.survey.token;

import java.util.Optional;

public interface OpaqueTokenStore {
    void save(String tokenHash, OpaqueToken token);
    Optional<OpaqueToken> find(String tokenHash);
    void delete(String tokenHash);
}
