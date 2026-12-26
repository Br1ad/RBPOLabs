package com.example.survey.security;

import com.example.survey.token.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import java.time.Duration;

@Configuration
public class TokenConfig {
    @Bean
    JwtService jwtService(@Value("${app.jwt.owner-name}") String ownerName,
                          @Value("${app.jwt.access-ttl}") Duration accessTtl,
                          @Value("${app.jwt.refresh-ttl}") Duration refreshTtl) {
        return new JwtService(ownerName, accessTtl, refreshTtl);
    }

    @Bean
    OpaqueTokenStore opaqueTokenStore() { return new InMemoryOpaqueTokenStore(); }

    @Bean
    OpaqueTokenService opaqueTokenService(OpaqueTokenStore store) { return new OpaqueTokenService(store); }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
